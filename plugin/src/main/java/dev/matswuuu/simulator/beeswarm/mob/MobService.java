package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.hud.HudService;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.reward.GivenReward;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;
import dev.matswuuu.world.zone.WorldZone;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Gives every player their own copy of each configured mob and spawns it for them while they are in
 * its spawn zone. Only the player can see their copy.
 *
 * <p>A spawned mob chases the player, see {@link #tick()}: it walks towards them at its speed, finding
 * its way round obstacles, until they are within its reach. There it stops, faces the player and
 * strikes them every {@link Mob#getAttackAnimationDuration()}, each strike dealing
 * {@link Mob#getDamage()} to the player's own health with {@link Player#damage(double)}. The mob plays
 * its {@link Mob#getWalkAnimation() walk animation} while it walks and its
 * {@link Mob#getAttackAnimation() attack animation} for the same duration after each strike, see
 * {@link MobEntity#updateAnimation}. A player who dies of it gets their
 * health back instead: their mobs despawn, and they are sent to the spawn of their world with all
 * their bees, see {@link #onKilled}.
 *
 * <p>The player's bees fight the mobs, see {@link MobCombatService}. A bee cannot damage a mob of a
 * higher level than its own: its strikes miss. Every strike shows the player the damage dealt, or
 * {@value #MISS_TEXT} for a miss, over the striking bee. A killed mob gives its rewards, shows the player
 * the items it dropped where it died, counts towards
 * {@link KillMobRequirement} and comes back the next time the player walks into its spawn zone
 * after its respawn interval has passed. Standing in the zone does not bring it back. Until then,
 * the player sees a countdown over its spawn point.
 *
 * <p>A minigame can also {@link #summon} mobs of its own for a player. They fight and get fought like
 * any other mob, and may {@link MobBehavior#WANDER wander} rather than chase, but they have no spawn
 * zone or respawn: a killed one is gone for good, and {@link MobKillListener}s hear of it.
 *
 * <p>The zone listeners and respawn countdowns are registered once, when the service is created: a
 * config reload does not add or remove spawn zones or countdowns.
 */
@Slf4j
public class MobService implements Listener {

    public static final long TICKS_INTERVAL = 1;

    /**
     * How far from the side of the mob, horizontally, the player is within its reach.
     */
    private static final double REACH = 1.5;
    /**
     * How far above the top of the mob, or below its feet, the player's feet are still within its
     * reach.
     */
    private static final double VERTICAL_REACH = 1;
    /**
     * The least ticks between two searches for a path by the same mob.
     */
    private static final int PATH_INTERVAL_TICKS = 10;
    /**
     * How far, in blocks, the player moves from where a walking mob is heading before it looks for a
     * new path.
     */
    private static final double PATH_TARGET_TOLERANCE = 3;
    /**
     * How many random points of its wander zone a wandering mob tries before it gives up on finding a
     * spot for this tick.
     */
    private static final int WANDER_ATTEMPTS = 8;

    /**
     * How far above the top of the mob, in blocks, its respawn countdown floats.
     */
    private static final double RESPAWN_TEXT_LIFT = 0.5;
    /**
     * How far above the striking bee, in blocks, the text of a strike appears.
     */
    private static final double HIT_TEXT_LIFT = 0.3;
    private static final String MISS_TEXT = "§7промах";
    /**
     * How far above the top of a killed mob, in blocks, the items it dropped are shown.
     */
    private static final double REWARD_PICKUP_LIFT = 0.3;

    private final ConfigSupplier<MobConfig> mobConfig;
    private final SimulatorWorldService worldService;
    private final RewardService rewardService;
    private final GameObjectService gameObjectService;
    private final HudService hudService;
    private final RequirementService requirementService;
    private final VisualObjectService visualObjectService;
    private final ScalingTextService scalingTextService;
    /**
     * key = mob id, value = the respawn countdown of the mob, shared by every player
     */
    private final Map<String, MobRespawnText> respawnTexts = new HashMap<>();
    private final List<MobKillListener> killListeners = new ArrayList<>();
    /**
     * The player a mob is striking right now, {@code null} outside {@link #strike}. The damage and
     * death events of the strike are fired from within it.
     */
    private Player struck;
    /**
     * Whether the strike under way killed {@link #struck}.
     */
    private boolean struckDied;

    /**
     * Checks the spawn zone and spawn point of each configured mob, registers a zone listener for
     * each spawn zone and a respawn countdown for each mob.
     *
     * @throws IllegalStateException if a spawn zone or spawn point does not exist
     */
    public MobService(ConfigSupplier<MobConfig> mobConfig,
                      SimulatorWorldService worldService,
                      ZoneIntersectionService zoneIntersectionService,
                      RewardService rewardService,
                      GameObjectService gameObjectService,
                      HudService hudService,
                      RequirementService requirementService,
                      VisualObjectService visualObjectService,
                      ScalingTextService scalingTextService) {
        this.mobConfig = mobConfig;
        this.worldService = worldService;
        this.rewardService = rewardService;
        this.gameObjectService = gameObjectService;
        this.hudService = hudService;
        this.requirementService = requirementService;
        this.visualObjectService = visualObjectService;
        this.scalingTextService = scalingTextService;

        /* key = spawn zone name, value = ids of the mobs spawning in it */
        Map<String, List<String>> mobIdsByZone = new LinkedHashMap<>();
        for (MobDefinition definition : mobConfig.get().getMobs()) {
            worldService.requireZone(definition.getSpawnZone());
            worldService.requireLocation(definition.getSpawnPoint());

            mobIdsByZone.computeIfAbsent(definition.getSpawnZone(), _ -> new ArrayList<>())
                    .add(definition.getId());


            Location location = this.worldService.requireLocation(definition.getSpawnPoint()).clone().add(0, RESPAWN_TEXT_LIFT, 0);
            MobRespawnText respawnText = new MobRespawnText(
                    location,
                    definition.getId(),
                    definition.getDisplayName(),
                    definition.getLevel()
            );
            respawnTexts.put(definition.getId(), respawnText);
        }
        visualObjectService.addVisualObjects(respawnTexts.values());

        mobIdsByZone.forEach((zoneName, mobIds) -> {
            WorldZone zone = worldService.requireZone(zoneName);
            MobZoneListener listener = new MobZoneListener(zoneName, zone, mobIds, this);
            zoneIntersectionService.addListener(listener);
        });
    }

    public void registerKillListener(MobKillListener listener) {
        killListeners.add(listener);
    }

    public Optional<MobDefinition> getMobDefinition(String mobId) {
        return mobConfig.get().getMobs().stream()
                .filter(mobDefinition -> mobDefinition.getId().equals(mobId))
                .findFirst();
    }

    public MobDefinition requireMobDefinition(String mobId) {
        return getMobDefinition(mobId)
                .orElseThrow(() -> new IllegalStateException("No mob definition found for: %s".formatted(mobId)));
    }

    /**
     * Replaces the mobs loaded from the database with the player's copy of every configured mob. A
     * mob with {@code saveHealth} keeps the health it was loaded with, any other starts with its
     * maximum health. A mob killed before keeps its respawn time. Loaded mobs that are no longer
     * configured are dropped.
     */
    public void initMobs(BeeSwarmPlayer simulatorPlayer) {
        Map<String, Mob> loaded = new HashMap<>(simulatorPlayer.getMobs());
        simulatorPlayer.getMobs().clear();
        for (MobDefinition definition : mobConfig.get().getMobs()) {
            Mob mob = createMob(definition);
            Mob loadedMob = loaded.get(mob.getId());
            mob.setHealth(getInitialHealth(mob, loadedMob));
            mob.setRespawnAt(loadedMob == null ? 0 : loadedMob.getRespawnAt());
            simulatorPlayer.getMobs().put(mob.getId(), mob);
        }
    }

    private Mob createMob(MobDefinition definition) {
        return Mob.builder()
                .entityTypeId(definition.getEntityTypeId())
                .id(definition.getId())
                .displayName(definition.getDisplayName())
                .speed(definition.getSpeed())
                .width(definition.getWidth())
                .height(definition.getHeight())
                .maxHealth(definition.getMaxHealth())
                .damage(definition.getDamage())
                .modelDisplay(definition.getModelDisplay())
                .walkAnimation(definition.getWalkAnimation())
                .attackAnimation(definition.getAttackAnimation())
                .attackAnimationDuration(definition.getAttackAnimationDuration())
                .level(definition.getLevel())
                .respawnInterval(definition.getRespawnInterval())
                .spawnZone(worldService.requireZone(definition.getSpawnZone()))
                .spawnPoint(worldService.requireLocation(definition.getSpawnPoint()))
                .rewards(List.copyOf(definition.getRewards()))
                .saveHealth(definition.isSaveHealth())
                .build();
    }

    private double getInitialHealth(Mob mob, Mob loaded) {
        if (!mob.isSaveHealth() || loaded == null) {
            return mob.getMaxHealth();
        }
        return Math.min(loaded.getHealth(), mob.getMaxHealth());
    }

    /**
     * Spawns the player's mob at its spawn point, unless it is already spawned or was killed and
     * its respawn interval has not passed yet. A mob with {@link Mob#isSaveHealth()} keeps its
     * health, unless it is dead; any other spawns with its maximum health.
     */
    public void spawn(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        if (mob.getEntity() != null || mob.isRespawning(System.currentTimeMillis())) {
            return;
        }

        mob.setRespawnAt(0);
        if (!mob.isSaveHealth() || mob.getHealth() <= 0) {
            mob.setHealth(mob.getMaxHealth());
        }

        MobEntity entity = new MobEntity(
                FakeEntityAPI.getInstance(), mob, simulatorPlayer.getId(), mob.getSpawnPoint());
        entity.spawn();
        mob.setEntity(entity);
    }

    /**
     * Despawns the mob, if it is spawned.
     */
    public void despawn(Mob mob) {
        MobEntity entity = mob.getEntity();
        if (entity != null) {
            mob.setEntity(null);
            entity.remove();
        }
    }

    /**
     * Spawns a mob of a minigame's own for the player at the location, with its maximum health. It
     * fights the player and their bees like any other mob until it is killed or
     * {@link #dismiss dismissed}, and has no spawn zone or respawn.
     *
     * @param mob a mob built for the player alone, not one of their copies of the world's mobs
     */
    public void summon(BeeSwarmPlayer simulatorPlayer, Mob mob, Location location) {
        mob.setRespawnAt(0);
        mob.setHealth(mob.getMaxHealth());
        MobEntity entity = new MobEntity(FakeEntityAPI.getInstance(), mob, simulatorPlayer.getId(), location);
        entity.spawn();
        mob.setEntity(entity);
        simulatorPlayer.getSummonedMobs().add(mob);
    }

    /**
     * Despawns a {@link #summon summoned} mob for good, if it is still around.
     */
    public void dismiss(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        removeSummoned(simulatorPlayer, mob);
        despawn(mob);
    }

    /**
     * Mobs compare by value, so two summoned mobs of the same kind could be equal: this removes the
     * very one given.
     *
     * @return whether the mob was summoned for the player
     */
    private static boolean removeSummoned(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        return simulatorPlayer.getSummonedMobs().removeIf(summoned -> summoned == mob);
    }

    /**
     * Despawns every mob of the player, and dismisses the ones summoned for them, as when they leave
     * the server.
     */
    public void despawnAll(BeeSwarmPlayer simulatorPlayer) {
        simulatorPlayer.getMobs().values().forEach(this::despawn);
        for (Mob mob : List.copyOf(simulatorPlayer.getSummonedMobs())) {
            dismiss(simulatorPlayer, mob);
        }
    }

    /**
     * Sends the player the time left on the mob's respawn countdown, if they are viewing it.
     */
    private void updateRespawnText(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        MobRespawnText text = respawnTexts.get(mob.getId());
        if (text != null) {
            visualObjectService.updateViewers(simulatorPlayer, text);
        }
    }

    /**
     * Moves the chase of every spawned mob on by a tick.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's mobs.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        for (Player player : Bukkit.getOnlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(player.getUniqueId());
            if (simulatorPlayer == null) continue;

            try {
                for (Mob mob : simulatorPlayer.getAllMobs()) {
                    boolean killed = mob.getBehavior() == MobBehavior.WANDER
                            ? wander(player, mob, tick)
                            : pursue(player, mob, tick);
                    // A killed player's mobs are despawned by now, so this only reaches a living one.
                    MobEntity entity = mob.getEntity();
                    if (entity != null) {
                        entity.updateAnimation(tick);
                    }
                    // A player who died is on their way to the spawn: the other mobs do not strike them.
                    if (killed) break;
                }
            } catch (Exception exception) {
                log.error("Failed to move mobs. playerId={}", simulatorPlayer.getId(), exception);
            }
        }
    }

    /**
     * @return whether the mob killed the player
     */
    private boolean pursue(Player player, Mob mob, int tick) {
        MobEntity entity = mob.getEntity();
        if (entity == null) return false;

        Location playerLocation = player.getLocation();
        Location location = entity.getLocation();
        if (!Objects.equals(location.getWorld(), playerLocation.getWorld())) return false;

        if (isWithinReach(mob, location, playerLocation)) {
            entity.stopMoving();
            entity.lookAt(playerLocation);
            if (mob.getDamage() <= 0 || tick < entity.getNextAttackTick()) return false;

            entity.setNextAttackTick(tick + BeeSwarm.animationTicks(mob.getAttackAnimationDuration()));
            entity.playSwing();
            entity.playAttack(tick);
            return strike(player, mob);
        }

        // No path leads to a player in mid-air: the mob keeps the one it has until they land.
        if (mob.getSpeed() <= 0 || tick < entity.getNextPathTick() || !player.isOnGround()) return false;

        // Still on its way to where the player is, give or take: the path it has will do.
        Location pathTarget = entity.getPathTarget();
        if (entity.getNavigator().isActive() && pathTarget != null
                && pathTarget.distanceSquared(playerLocation) <= PATH_TARGET_TOLERANCE * PATH_TARGET_TOLERANCE) {
            return false;
        }

        entity.setNextPathTick(tick + PATH_INTERVAL_TICKS);
        entity.setPathTarget(playerLocation.clone());
        entity.moveTo(playerLocation, mob.getSpeed());
        return false;
    }

    /**
     * Moves a {@link MobBehavior#WANDER wandering} mob on: it heads for a random spot of its wander
     * zone whenever it has none, and strikes the player in passing, without stopping, while they are
     * within its reach.
     *
     * @return whether the mob killed the player
     */
    private boolean wander(Player player, Mob mob, int tick) {
        MobEntity entity = mob.getEntity();
        if (entity == null) return false;

        Location location = entity.getLocation();
        Location playerLocation = player.getLocation();
        if (Objects.equals(location.getWorld(), playerLocation.getWorld())
                && isWithinReach(mob, location, playerLocation)
                && mob.getDamage() > 0 && tick >= entity.getNextAttackTick()) {
            entity.setNextAttackTick(tick + BeeSwarm.animationTicks(mob.getAttackAnimationDuration()));
            entity.playSwing();
            entity.playAttack(tick);
            if (strike(player, mob)) return true;
        }

        WorldZone zone = mob.getWanderZone();
        if (zone == null || mob.getSpeed() <= 0) return false;
        if (entity.getNavigator().isActive() || tick < entity.getNextPathTick()) return false;

        entity.setNextPathTick(tick + PATH_INTERVAL_TICKS);
        randomPoint(zone).ifPresent(target -> entity.moveTo(target, mob.getSpeed()));
        return false;
    }

    /**
     * @return the center of the bottom of a random block of the zone a mob can stand in: one that is
     * not solid, over one that is. Empty if {@value #WANDER_ATTEMPTS} random columns of the zone have
     * none, as they may for a zone that is not a box.
     */
    public static Optional<Location> randomPoint(WorldZone zone) {
        Location min = zone.getMin();
        Location max = zone.getMax();
        int minY = (int) Math.floor(min.getY());
        int maxY = (int) Math.floor(max.getY());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < WANDER_ATTEMPTS; attempt++) {
            int x = (int) Math.floor(min.getX() + random.nextDouble() * Math.max(0, max.getX() - min.getX()));
            int z = (int) Math.floor(min.getZ() + random.nextDouble() * Math.max(0, max.getZ() - min.getZ()));
            for (int y = minY; y <= maxY; y++) {
                Block block = zone.getWorld().getBlockAt(x, y, z);
                if (zone.contains(block) && !block.getType().isSolid()
                        && block.getRelative(BlockFace.DOWN).getType().isSolid()) {
                    return Optional.of(block.getLocation().add(0.5, 0, 0.5));
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isWithinReach(Mob mob, Location location, Location playerLocation) {
        double reach = mob.getWidth() / 2.0 + REACH;
        double dx = playerLocation.getX() - location.getX();
        double dz = playerLocation.getZ() - location.getZ();
        double dy = playerLocation.getY() - location.getY();
        return dx * dx + dz * dz <= reach * reach
                && dy >= -VERTICAL_REACH && dy <= mob.getHeight() + VERTICAL_REACH;
    }

    /**
     * Deals the mob's damage to the player.
     *
     * @return whether it killed the player
     */
    private boolean strike(Player player, Mob mob) {
        return damage(player, mob.getDamage());
    }

    /**
     * Deals damage to the player's own health the way a mob's strike does, for the hazards of the
     * fight that are not mobs themselves. Damage simulator-core would cancel gets through, and a
     * player it kills is taken out of the fight instead of dying, see {@link #onKilled}.
     *
     * @param amount in vanilla health points: {@code 2} is one heart
     * @return whether it killed the player
     */
    public boolean damage(Player player, double amount) {
        if (amount <= 0) return false;

        struck = player;
        struckDied = false;
        try {
            player.damage(amount);
        } finally {
            struck = null;
        }
        if (struckDied) {
            onKilled(player);
        }
        return struckDied;
    }

    /**
     * Ends the fight of a player a mob killed: despawns their mobs and sends them to the spawn of the
     * world they are in, which takes their bees along at once, see {@link BeeSwarmService#recall}.
     * Runs once the strike is over rather than from within the death itself.
     */
    private void onKilled(Player player) {
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        despawnAll(simulatorPlayer);
        worldService.teleport(simulatorPlayer, worldService.requireWorld(player.getWorld()));
        log.debug("Player killed by a mob. playerId={}", simulatorPlayer.getId());
    }

    /**
     * Lets the strike of a mob through. Everything else that damages a player stays cancelled by
     * simulator-core, which is why this runs after it.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDamage(EntityDamageEvent event) {
        if (struck != null && event.getEntity() == struck) {
            event.setCancelled(false);
        }
    }

    /**
     * A player killed by a mob does not die: they get their health back, and {@link #onKilled} takes
     * them out of the fight.
     */
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (player != struck) return;

        struckDied = true;
        event.setCancelled(true);
        player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
    }

    /**
     * @return whether the bee attacks mobs at all: a bee without damage or an attack cooldown does not
     */
    public boolean canAttack(Bee bee) {
        BigNumber damage = bee.getDamage();
        return damage != null && damage.greaterThan(BigNumber.ZERO)
                && bee.getAttackAnimationDuration() != null;
    }

    /**
     * @return whether the bee can damage the mob: it {@link #canAttack attacks} and the mob's level is
     * not higher than its own
     */
    public boolean canDamage(Bee bee, Mob mob) {
        return canAttack(bee) && bee.getLevel() >= mob.getLevel();
    }

    /**
     * Picks the mob the bee attacks: the one nearest to the player, however far it is and even if
     * its level is above the bee's, in which case the bee's strikes miss.
     *
     * @param ownerLocation where the player stands
     * @return the spawned mob of the player that the bee attacks, or empty if none is spawned or the
     * bee does not {@link #canAttack attack}
     */
    public Optional<Mob> findTarget(BeeSwarmPlayer simulatorPlayer, Bee bee, Location ownerLocation) {
        if (!canAttack(bee)) return Optional.empty();

        Mob nearest = nearest(simulatorPlayer.getMobs().values(), ownerLocation, null);
        nearest = nearest(simulatorPlayer.getSummonedMobs(), ownerLocation, nearest);
        return Optional.ofNullable(nearest);
    }

    /**
     * @param nearest the nearest mob found so far, {@code null} for none
     * @return the spawned mob of {@code mobs} nearer to the location than {@code nearest}, or
     * {@code nearest} if none is
     */
    private static Mob nearest(Iterable<Mob> mobs, Location ownerLocation, Mob nearest) {
        double nearestDistance = nearest == null
                ? Double.MAX_VALUE
                : nearest.getEntity().getLocation().distanceSquared(ownerLocation);
        for (Mob mob : mobs) {
            MobEntity entity = mob.getEntity();
            if (entity == null) continue;

            Location location = entity.getLocation();
            if (!Objects.equals(location.getWorld(), ownerLocation.getWorld())) continue;

            double distance = location.distanceSquared(ownerLocation);
            if (distance < nearestDistance) {
                nearest = mob;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    /**
     * The bee strikes the player's mob, dealing its damage, and kills the mob if that takes the last
     * of its health. The strike of a bee whose level is below the mob's misses. Nothing happens if the
     * mob is not spawned or the bee does not {@link #canAttack attack}.
     *
     * @param beeLocation where the bee is as the strike lands, which the text of the strike appears over
     * @return whether the strike killed the mob
     */
    public boolean hit(BeeSwarmPlayer simulatorPlayer, Mob mob, Bee bee, Location beeLocation) {
        MobEntity entity = mob.getEntity();
        if (entity == null || !canAttack(bee)) {
            return false;
        }

        Location textLocation = beeLocation.clone().add(0, HIT_TEXT_LIFT, 0);
        if (!canDamage(bee, mob)) {
            scalingTextService.show(simulatorPlayer, textLocation, MISS_TEXT);
            return false;
        }

        scalingTextService.show(simulatorPlayer, textLocation, "§c" + bee.getDamage().getFormatted());
        mob.setHealth(Math.max(0, mob.getHealth() - bee.getDamage().toDouble()));
        if (mob.getHealth() > 0) {
            entity.updateHealth();
            entity.playHurt();
            return false;
        }

        kill(simulatorPlayer, mob);
        return true;
    }

    /**
     * Despawns the mob until its respawn interval passes, or for good if it was
     * {@link #summon summoned}, gives the player its rewards, counts the kill towards
     * {@link KillMobRequirement} and tells the {@link MobKillListener}s.
     */
    private void kill(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        Location deathLocation = mob.getEntity().getLocation().clone().add(0, mob.getHeight() + REWARD_PICKUP_LIFT, 0);
        despawn(mob);
        mob.setHealth(0);
        boolean summoned = removeSummoned(simulatorPlayer, mob);
        if (!summoned) {
            mob.setRespawnAt(System.currentTimeMillis() + mob.getRespawnInterval().toMillis());
            updateRespawnText(simulatorPlayer, mob);
        }

        List<GivenReward> givenRewards = rewardService.reward(mob.getRewards(), simulatorPlayer);
        showRewardPickups(simulatorPlayer, deathLocation, givenRewards);
        requirementService.callListeners(
                simulatorPlayer,
                KillMobRequirement.class,
                new RequirementListener.Context(Map.of(
                        KillMobRequirement.QUANTITY, new BigNumber(1),
                        KillMobRequirement.MOB_NAME, mob.getId()
                ))
        );
        for (MobKillListener listener : killListeners) {
            try {
                listener.onKill(simulatorPlayer, mob, summoned);
            } catch (Exception exception) {
                log.error("Mob kill listener failed. playerId={}, mobId={}",
                        simulatorPlayer.getId(), mob.getId(), exception);
            }
        }
        log.debug("Mob killed. playerId={}, mobId={}, summoned={}", simulatorPlayer.getId(), mob.getId(), summoned);
    }

    /**
     * Shows the player each game object the mob dropped, with the amount given, where the mob died.
     * Rewards that are not game objects, such as stats, have no item to show and are skipped.
     */
    private void showRewardPickups(BeeSwarmPlayer simulatorPlayer, Location location, List<GivenReward> givenRewards) {
        for (GivenReward givenReward : givenRewards) {
            if (!(givenReward.reward() instanceof GameObjectReward reward)) continue;

            GameObject item = gameObjectService.create(reward.getName());
            hudService.showWorldItemPickup(simulatorPlayer, location, item, givenReward.times());
        }
    }

}
