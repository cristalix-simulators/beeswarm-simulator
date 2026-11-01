package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.swarm.SwarmBeeData;
import dev.matswuuu.simulator.game.GameObjectService;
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
import java.util.random.RandomGenerator;

/**
 * Has the bees of every swarm spawn their abilities as tokens next to their owner, and applies an
 * ability through its {@link BeeAbilityHandler} when the owner walks into its token.
 *
 * <p>A bee rolls each of its abilities once per cooldown window
 * ({@link BeeAbilityProperties#getSpawnCooldown()}) while it is in a state matching one of the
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

    private final GameObjectService gameObjectService;
    private final BeeSwarmService beeSwarmService;
    private final ZoneIntersectionService zoneIntersectionService;
    private final VisualObjectService visualObjectService;
    private final Map<AbilitySpawnType, AbilityStateProvider> stateProviders = new EnumMap<>(AbilitySpawnType.class);
    private final Map<Class<? extends BeeAbility>, BeeAbilityHandler<?>> handlers = new HashMap<>();
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = ability name
     */
    private final Map<String, BeeAbility> abilities = new HashMap<>();
    /**
     * key = owner id, then token id
     */
    private final Map<UUID, Map<UUID, AbilityToken>> tokens = new HashMap<>();
    /**
     * Names of the abilities already warned about having no handler, so the warning is logged once
     * per config load.
     */
    private final Set<String> warnedNoHandler = new HashSet<>();

    public BeeAbilityService(ConfigSupplier<BeeConfig> beeConfig,
                             GameObjectService gameObjectService,
                             BeeSwarmService beeSwarmService,
                             ZoneIntersectionService zoneIntersectionService,
                             VisualObjectService visualObjectService) {
        this.gameObjectService = gameObjectService;
        this.beeSwarmService = beeSwarmService;
        this.zoneIntersectionService = zoneIntersectionService;
        this.visualObjectService = visualObjectService;

        loadAbilities(beeConfig.get());
        beeConfig.onReload(this::loadAbilities);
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

    private void loadAbilities(BeeConfig config) {
        abilities.clear();
        warnedNoHandler.clear();
        for (BeeAbility ability : config.getAbilities()) {
            if (abilities.putIfAbsent(ability.getName(), ability) != null) {
                log.warn("Duplicate bee ability name. abilityName={}", ability.getName());
            }
        }

        for (BeeDefinition definition : config.getBees()) {
            for (BeeAbilityProperties properties : definition.getAbilities()) {
                if (!abilities.containsKey(properties.getName())) {
                    log.warn("Bee references unknown ability. beeName={}, abilityName={}",
                            definition.getName(), properties.getName());
                }
            }
        }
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
        List<AbilityToken> expired = new ArrayList<>();
        for (Map<UUID, AbilityToken> ownerTokens : tokens.values()) {
            for (AbilityToken token : ownerTokens.values()) {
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

            Optional<BeeDefinition> definition = gameObjectService.getDefinition(bee.getName());
            if (definition.isEmpty()) continue;

            BeeAbilityState state = swarm.getAbilityState(slotId);
            for (BeeAbilityProperties properties : definition.get().getAbilities()) {
                BeeAbility ability = abilities.get(properties.getName());
                if (ability == null) continue;
                if (!state.isReady(ability.getName(), tick)) continue;
                if (!isInSpawnState(ability, swarm, slotId, tick)) continue;

                state.setReadyTick(ability.getName(), afterTicks(tick, properties.getSpawnCooldown()));
                if (!hasHandler(ability)) continue;
                if (random.nextDouble() < properties.getProbability()) {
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

        UUID ownerId = swarm.getOwner().getId();
        UUID tokenId = UUID.randomUUID();
        World world = ownerLocation.getWorld();
        double x = beeLocation.get().getX();
        double z = beeLocation.get().getZ();
        Location point = new Location(world, x, groundY(world, x, ownerLocation.getY(), z), z);

        String zoneName = AbilityTokenZoneListener.zoneName(tokenId);
        Cube zone = new Cube(zoneName, null,
                point.clone().add(-TOKEN_HALF_WIDTH, 0, -TOKEN_HALF_WIDTH),
                point.clone().add(TOKEN_HALF_WIDTH, TOKEN_HEIGHT, TOKEN_HALF_WIDTH));
        AbilityTokenZoneListener zoneListener = new AbilityTokenZoneListener(zone, zoneName, ownerId,
                simulatorPlayer -> collect(ownerId, tokenId, simulatorPlayer));

        WorldDisplay display = new WorldDisplay(point);
        display.setModelDisplay(ability.getModelDisplay());
        display.getWhoCanView().add(ownerId);

        AbilityToken token = new AbilityToken(tokenId, ownerId, slotId, bee, ability, display, zoneListener,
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
     * @return whether the ability has a handler, warning once per ability name if it has none
     */
    private boolean hasHandler(BeeAbility ability) {
        if (getHandler(ability) != null) return true;

        if (warnedNoHandler.add(ability.getName())) {
            log.warn("No handler for bee ability, so it never spawns. abilityName={}, abilityType={}",
                    ability.getName(), ability.getClass().getName());
        }
        return false;
    }

    /**
     * Runs from inside the zone transition of the token's zone, which tolerates the zone being
     * removed meanwhile.
     */
    private void collect(UUID ownerId, UUID tokenId, BeeSwarmPlayer simulatorPlayer) {
        Map<UUID, AbilityToken> ownerTokens = tokens.get(ownerId);
        AbilityToken token = ownerTokens == null ? null : ownerTokens.get(tokenId);
        if (token == null) return;

        removeToken(token);
        BeeAbility ability = token.getAbility();
        BeeAbilityHandler<BeeAbility> handler = getHandler(ability);
        // Cannot happen: a token only spawns with a handler, and handlers are never unregistered.
        if (handler == null) return;

        handler.onCollect(simulatorPlayer, token.getBee(), ability);
    }

    @SuppressWarnings("unchecked")
    private BeeAbilityHandler<BeeAbility> getHandler(BeeAbility ability) {
        return (BeeAbilityHandler<BeeAbility>) handlers.get(ability.getClass());
    }

    /**
     * Despawns every token of the player, as when they leave the server.
     */
    public void removeTokens(BeeSwarmPlayer simulatorPlayer) {
        Map<UUID, AbilityToken> ownerTokens = tokens.get(simulatorPlayer.getId());
        if (ownerTokens == null) return;

        List.copyOf(ownerTokens.values()).forEach(this::removeToken);
    }

    private void removeToken(AbilityToken token) {
        Map<UUID, AbilityToken> ownerTokens = tokens.get(token.getOwnerId());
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
