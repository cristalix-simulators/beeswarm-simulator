package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectBeeAbilityRequirement;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.visual.worlddisplay.WorldDisplay;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;
import dev.matswuuu.world.zone.Cube;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

/**
 * Has the bees of every swarm spawn their abilities as tokens next to their owner, and applies an
 * ability through its {@link BeeAbilityHandler} when the owner walks into its token.
 *
 * <p>A bee rolls each of its {@link Bee#getAbilities() abilities} once per cooldown window
 * ({@link BeeAbility#getSpawnCooldown()}) while it is in a state matching one of the
 * ability's {@link BeeAbility#getSpawnTypes() spawn types}, as told by the
 * {@link AbilityStateProvider}s. The cooldown restarts after every roll, successful or not. A spawn
 * type without a provider never matches.
 *
 * <p>A token is a {@link WorldDisplay} plus a zone, both visible to the owner only. It lies under the
 * bee on the ground (see {@link #groundY(World, double, double, double)}), so walking into it works,
 * and despawns after {@link BeeAbility#getTokenLifetime()} uncollected. An ability without a
 * registered {@link BeeAbilityHandler} never spawns a token. Tokens are runtime only.
 */
@Slf4j
public class BeeAbilityService {

    public static final long TICKS_INTERVAL = 5;

    private static final double TOKEN_HALF_WIDTH = 0.5;
    private static final double TOKEN_HEIGHT = 1;
    private static final long MILLIS_PER_TICK = 50;
    /**
     * How many blocks below the owner's feet block the ground under a token is searched for.
     */
    private static final int GROUND_SCAN_DEPTH = 4;

    private final Map<AbilitySpawnType, AbilityStateProvider> stateProviders = new EnumMap<>(AbilitySpawnType.class);
    private final Map<Class<? extends BeeAbility>, BeeAbilityHandler<?>> handlers = new HashMap<>();
    private final ConfigSupplier<BeeConfig> beeConfig;
    private final BeeSwarmService beeSwarmService;
    private final ZoneIntersectionService zoneIntersectionService;
    private final VisualObjectService visualObjectService;
    private final RequirementService requirementService;

    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = owner id, then token id
     */
    private final Map<UUID, Map<UUID, AbilityToken<?>>> tokens = new HashMap<>();

    public BeeAbilityService(ConfigSupplier<BeeConfig> beeConfig,
                             BeeSwarmService beeSwarmService,
                             ZoneIntersectionService zoneIntersectionService,
                             VisualObjectService visualObjectService,
                             RequirementService requirementService) {
        this.beeConfig = beeConfig;
        this.beeSwarmService = beeSwarmService;
        this.zoneIntersectionService = zoneIntersectionService;
        this.visualObjectService = visualObjectService;
        this.requirementService = requirementService;

        validateAbilities(beeConfig.get());
        beeConfig.onReload(BeeAbilityService::validateAbilities);
    }

    private static void validateAbilities(BeeConfig config) {
        Set<String> names = new HashSet<>();
        for (BeeAbilityDefinition ability : config.getAbilities()) {
            if (!names.add(ability.getName())) {
                log.warn("Duplicate bee ability name. abilityName={}", ability.getName());
            }
        }

        for (BeeDefinition definition : config.getBees()) {
            for (BeeAbilityProperties properties : definition.getAbilities()) {
                if (!names.contains(properties.getName())) {
                    log.warn("Bee references unknown ability. beeName={}, abilityName={}",
                            definition.getName(), properties.getName());
                }
            }
        }
    }

    /**
     * @return the ability definition with the given name, the first one if the name is duplicated
     */
    public Optional<BeeAbilityDefinition> getDefinition(String name) {
        for (BeeAbilityDefinition definition : beeConfig.get().getAbilities()) {
            if (definition.getName().equals(name)) {
                return Optional.of(definition);
            }
        }
        return Optional.empty();
    }

    /**
     * @throws IllegalArgumentException if a provider for the same spawn type is already registered
     */
    public void registerStateProvider(AbilityStateProvider provider) {
        if (stateProviders.putIfAbsent(provider.getSpawnType(), provider) != null) {
            throw new IllegalArgumentException("Duplicate ability state provider. spawnType=" + provider.getSpawnType());
        }
    }

    public <T extends BeeAbility> void registerHandler(Class<T> type, BeeAbilityHandler<T> handler) {
        handlers.put(type, handler);
    }

    /**
     * Despawns the expired tokens, then rolls the abilities of every bee of every online owner.
     *
     * <p>A failure is contained to its swarm, so it does not stall everyone else's abilities.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        removeExpiredTokens(tick);

        for (BeeSwarm swarm : beeSwarmService.getSwarms()) {
            BeeSwarmPlayer owner = swarm.getOwner();
            // Without a world or the mods, the owner can never receive a token's zone.
            if (owner.getCurrentWorld() == null || !owner.isModsLoaded()) continue;

            Player player = owner.getPlayer();
            if (player == null) continue;

            try {
                tickSwarm(swarm, player.getLocation(), tick);
            } catch (Exception exception) {
                log.error("Failed to tick bee abilities. playerId={}", owner.getId(), exception);
            }
        }
    }

    private void removeExpiredTokens(int tick) {
        List<AbilityToken<?>> expired = new ArrayList<>();
        for (Map<UUID, AbilityToken<?>> ownerTokens : tokens.values()) {
            for (AbilityToken<?> token : ownerTokens.values()) {
                if (token.getExpireTick() <= tick) {
                    expired.add(token);
                }
            }
        }
        expired.forEach(this::removeToken);
    }

    private void tickSwarm(BeeSwarm swarm, Location ownerLocation, int tick) {
        BeeSwarmPlayer owner = swarm.getOwner();
        for (SwarmBeeData data : swarm.getBees()) {
            int slotId = data.getSlotId();
            Bee bee = owner.getHiveSlot(slotId).map(HiveSlot::getBee).orElse(null);
            if (bee == null) continue;

            BeeAbilityState state = swarm.getAbilityState(slotId);
            for (BeeAbility ability : bee.getAbilities()) {
                if (!state.isReady(ability.getName(), tick)) continue;
                if (!isInSpawnState(ability, swarm, slotId, tick)) continue;

                state.setReadyTick(ability.getName(), afterTicks(tick, ability.getSpawnCooldown()));
                if (getHandler(ability) == null) continue;
                if (random.nextDouble() < ability.getProbability()) {
                    spawn(swarm, slotId, bee, ability, ownerLocation, tick);
                }
            }
        }
    }

    private boolean isInSpawnState(BeeAbility ability, BeeSwarm swarm, int slotId, int tick) {
        for (AbilitySpawnType spawnType : ability.getSpawnTypes()) {
            AbilityStateProvider provider = stateProviders.get(spawnType);
            if (provider != null && provider.isActive(swarm, slotId, tick)) {
                return true;
            }
        }
        return false;
    }

    private void spawn(BeeSwarm swarm, int slotId, Bee bee, BeeAbility ability, Location ownerLocation, int tick) {
        Optional<Location> beeLocation = swarm.getBeeLocation(slotId, ownerLocation, tick);
        if (beeLocation.isEmpty()) return;

        World world = ownerLocation.getWorld();
        double x = beeLocation.get().getX();
        double z = beeLocation.get().getZ();
        Location point = new Location(world, x, groundY(world, x, ownerLocation.getY(), z), z);
        spawn(swarm.getOwner().getId(), slotId, bee, ability, point, tick);
    }

    /**
     * Spawns a token of the bee's ability on the ground under the location, skipping the probability
     * roll and the cooldown, as an admin command does.
     *
     * @param slotId the hive slot of the bee
     * @return whether the token spawned: an ability without a registered handler never does
     */
    public boolean spawnAt(BeeSwarmPlayer owner, int slotId, Bee bee, BeeAbility ability, Location location) {
        if (getHandler(ability) == null) return false;

        World world = location.getWorld();
        double x = location.getX();
        double z = location.getZ();
        Location point = new Location(world, x, groundY(world, x, location.getY(), z), z);
        spawn(owner.getId(), slotId, bee, ability, point, MinecraftServer.currentTick);
        return true;
    }

    private void spawn(UUID ownerId, int slotId, Bee bee, BeeAbility ability, Location point, int tick) {
        UUID tokenId = UUID.randomUUID();
        String zoneName = AbilityTokenZoneListener.zoneName(tokenId);
        Cube zone = new Cube(zoneName, null,
                point.clone().add(-TOKEN_HALF_WIDTH, 0, -TOKEN_HALF_WIDTH),
                point.clone().add(TOKEN_HALF_WIDTH, TOKEN_HEIGHT, TOKEN_HALF_WIDTH));
        AbilityTokenZoneListener zoneListener = new AbilityTokenZoneListener(zone, zoneName, ownerId,
                simulatorPlayer -> collect(ownerId, tokenId, simulatorPlayer));

        WorldDisplay display = new WorldDisplay(point);
        display.setModelDisplay(ability.getModelDisplay());
        display.getWhoCanView().add(ownerId);

        AbilityToken<?> token = new AbilityToken<>(tokenId, ownerId, slotId, bee, ability, point.clone(), display, zoneListener,
                afterTicks(tick, ability.getTokenLifetime()));
        tokens.computeIfAbsent(ownerId, _ -> new HashMap<>()).put(tokenId, token);
        visualObjectService.addVisualObjects(display);
        zoneIntersectionService.addListener(zoneListener);
    }

    /**
     * Finds the ground a token at the x/z lies on: the top of the first solid block scanning down from
     * the block above the owner's feet to {@value #GROUND_SCAN_DEPTH} blocks below them, so a jumping
     * or falling owner and uneven ground still leave the token collectable.
     *
     * @return the Y of the top of that block, or the owner's feet block Y if there is none in range
     */
    private static int groundY(World world, double x, double ownerY, double z) {
        int blockX = Location.locToBlock(x);
        int blockZ = Location.locToBlock(z);
        int feetY = Location.locToBlock(ownerY);
        int minY = Math.max(0, feetY - GROUND_SCAN_DEPTH);
        for (int y = Math.min(feetY + 1, world.getMaxHeight() - 1); y >= minY; y--) {
            if (world.getBlockAt(blockX, y, blockZ).getType().isSolid()) {
                return y + 1;
            }
        }
        return feetY;
    }

    /**
     * Runs from inside the zone transition of the token's zone, which tolerates the zone being
     * removed meanwhile.
     */
    @SuppressWarnings("unchecked")
    private AbilityToken<?> collect(UUID ownerId, UUID tokenId, BeeSwarmPlayer simulatorPlayer) {
        Map<UUID, AbilityToken<?>> ownerTokens = tokens.get(ownerId);
        AbilityToken<?> token = ownerTokens == null ? null : ownerTokens.get(tokenId);
        if (token == null) return null;

        removeToken(token);
        BeeAbilityHandler<BeeAbility> handler = getHandler(token.getAbility());
        // Cannot happen: a token only spawns with a handler, and handlers are never unregistered.
        if (handler == null) return token;

        // Safe: the handler is looked up by the class of the token's own ability.
        handler.onCollect(simulatorPlayer, (AbilityToken<BeeAbility>) token);
        requirementService.callListeners(
                simulatorPlayer,
                CollectBeeAbilityRequirement.class,
                new RequirementListener.Context(Map.of(
                        CollectBeeAbilityRequirement.QUANTITY, new BigNumber(1),
                        CollectBeeAbilityRequirement.ABILITY_NAME, token.getAbility().getName()
                ))
        );
        return token;
    }

    /**
     * Collects every token of the player matching the filter, as if they walked into each one.
     *
     * <p>A token collected meanwhile by the handler of another one is skipped. Main thread only.
     *
     * @return the collected tokens, in no particular order
     */
    public List<AbilityToken<?>> collectTokens(BeeSwarmPlayer simulatorPlayer, Predicate<AbilityToken<?>> filter) {
        UUID ownerId = simulatorPlayer.getId();
        Map<UUID, AbilityToken<?>> ownerTokens = tokens.get(ownerId);
        if (ownerTokens == null) return List.of();

        List<AbilityToken<?>> collected = new ArrayList<>();
        for (AbilityToken<?> token : List.copyOf(ownerTokens.values())) {
            if (!filter.test(token)) continue;

            AbilityToken<?> collectedToken = collect(ownerId, token.getId(), simulatorPlayer);
            if (collectedToken != null) {
                collected.add(collectedToken);
            }
        }
        return collected;
    }

    @SuppressWarnings("unchecked")
    private BeeAbilityHandler<BeeAbility> getHandler(BeeAbility ability) {
        return (BeeAbilityHandler<BeeAbility>) handlers.get(ability.getClass());
    }

    /**
     * Despawns every token of the player and stops their running abilities through
     * {@link BeeAbilityHandler#stop(BeeSwarmPlayer)}, as when they leave the server.
     */
    public void removePlayer(BeeSwarmPlayer simulatorPlayer) {
        handlers.values().forEach(handler -> handler.stop(simulatorPlayer));

        Map<UUID, AbilityToken<?>> ownerTokens = tokens.get(simulatorPlayer.getId());
        if (ownerTokens == null) return;

        List.copyOf(ownerTokens.values()).forEach(this::removeToken);
    }

    private void removeToken(AbilityToken<?> token) {
        Map<UUID, AbilityToken<?>> ownerTokens = tokens.get(token.getOwnerId());
        if (ownerTokens == null || ownerTokens.remove(token.getId()) == null) return;
        if (ownerTokens.isEmpty()) {
            tokens.remove(token.getOwnerId());
        }

        visualObjectService.removeVisualObjects(token.getDisplay());
        zoneIntersectionService.removeListener(token.getZoneListener());
    }

    /**
     * @return the tick the duration after the given tick ends at, rounded up to a whole tick
     */
    private static int afterTicks(int tick, Duration duration) {
        long ticks = Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK);
        return (int) Math.min(Integer.MAX_VALUE, tick + ticks);
    }

}
