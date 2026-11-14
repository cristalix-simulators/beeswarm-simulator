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
     * Despawns every mob of the player, as when they leave the server.
     */
    public void despawnAll(BeeSwarmPlayer simulatorPlayer) {
        simulatorPlayer.getMobs().values().forEach(this::despawn);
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
                for (Mob mob : simulatorPlayer.getMobs().values()) {
                    boolean killed = pursue(player, mob, tick);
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
        struck = player;
        struckDied = false;
        try {
            player.damage(mob.getDamage());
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

        Mob nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Mob mob : simulatorPlayer.getMobs().values()) {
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
        return Optional.ofNullable(nearest);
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
     * Despawns the mob until its respawn interval passes, gives the player its rewards and counts the
     * kill towards {@link KillMobRequirement}.
     */
    private void kill(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        Location deathLocation = mob.getEntity().getLocation().clone().add(0, mob.getHeight() + REWARD_PICKUP_LIFT, 0);
        despawn(mob);
        mob.setHealth(0);
        mob.setRespawnAt(System.currentTimeMillis() + mob.getRespawnInterval().toMillis());
        updateRespawnText(simulatorPlayer, mob);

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
        log.debug("Mob killed. playerId={}, mobId={}", simulatorPlayer.getId(), mob.getId());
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
