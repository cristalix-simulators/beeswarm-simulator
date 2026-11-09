package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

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
 * <p>The player's bees fight the mobs, see {@link MobCombatService}. A bee cannot damage a mob of a
 * higher level than its own. A killed mob gives its rewards, counts towards
 * {@link KillMobRequirement} and comes back after its respawn interval, if the player is in its
 * spawn zone then, or the next time they walk into it otherwise.
 *
 * <p>The zone listeners are registered once, when the service is created: a config reload does not
 * add or remove spawn zones.
 */
@Slf4j
public class MobService {

    public static final long RESPAWN_TICKS_INTERVAL = 20;
    /**
     * How far from the player, in blocks, their bees pick the mobs they attack.
     */
    static final double TARGET_RADIUS = 16;

    private final ConfigSupplier<MobConfig> mobConfig;
    private final SimulatorWorldService worldService;
    private final RewardService rewardService;
    private final RequirementService requirementService;

    /**
     * Registers a zone listener for the spawn zone of each configured mob.
     *
     * @throws IllegalStateException if a spawn zone does not exist
     */
    public MobService(ConfigSupplier<MobConfig> mobConfig,
                      SimulatorWorldService worldService,
                      ZoneIntersectionService zoneIntersectionService,
                      RewardService rewardService,
                      RequirementService requirementService) {
        this.mobConfig = mobConfig;
        this.worldService = worldService;
        this.rewardService = rewardService;
        this.requirementService = requirementService;

        /* key = spawn zone name, value = ids of the mobs spawning in it */
        Map<String, List<String>> mobIdsByZone = new LinkedHashMap<>();
        for (MobDefinition definition : mobConfig.get().getMobs()) {
            mobIdsByZone.computeIfAbsent(definition.getSpawnZone(), _ -> new ArrayList<>())
                    .add(definition.getId());
        }

        mobIdsByZone.forEach((zoneName, mobIds) -> {
            MobZoneListener listener = new MobZoneListener(
                    zoneName, worldService.requireZone(zoneName), mobIds, this);
            zoneIntersectionService.addListener(listener);
        });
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
     * Spawns the mobs whose respawn interval has passed for every player standing in their spawn
     * zone. The players outside get them from the zone listener when they walk in.
     */
    public void respawnMobs() {
        long now = System.currentTimeMillis();
        for (Player player : Bukkit.getOnlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(player.getUniqueId());
            if (simulatorPlayer == null) continue;

            for (Mob mob : simulatorPlayer.getMobs().values()) {
                // A mob without a spawn zone is still the one loaded from the database, before initMobs.
                if (mob.getEntity() == null && mob.getRespawnAt() != 0 && !mob.isRespawning(now)
                        && mob.getSpawnZone() != null && mob.getSpawnZone().contains(player)) {
                    try {
                        spawn(simulatorPlayer, mob);
                    } catch (Exception exception) {
                        log.error("Failed to respawn mob. playerId={}, mobId={}",
                                simulatorPlayer.getId(), mob.getId(), exception);
                    }
                }
            }
        }
    }

    /**
     * @return whether the bee can damage the mob: a bee cannot damage a mob of a higher level than
     * its own, and a bee without damage or an attack cooldown cannot damage anything
     */
    public boolean canDamage(Bee bee, Mob mob) {
        BigNumber damage = bee.getDamage();
        return bee.getLevel() >= mob.getLevel()
                && damage != null && damage.greaterThan(BigNumber.ZERO)
                && bee.getAttackAnimationDuration() != null;
    }

    /**
     * @param ownerLocation where the player stands
     * @return the spawned mob of the player nearest to them, within reach of their bees, that the bee
     * can damage, or empty if there is none
     */
    public Optional<Mob> findTarget(BeeSwarmPlayer simulatorPlayer, Bee bee, Location ownerLocation) {
        Mob nearest = null;
        double nearestDistance = TARGET_RADIUS * TARGET_RADIUS;
        for (Mob mob : simulatorPlayer.getMobs().values()) {
            MobEntity entity = mob.getEntity();
            if (entity == null || !canDamage(bee, mob)) continue;

            Location location = entity.getLocation();
            if (!Objects.equals(location.getWorld(), ownerLocation.getWorld())) continue;

            double distance = location.distanceSquared(ownerLocation);
            if (distance <= nearestDistance) {
                nearest = mob;
                nearestDistance = distance;
            }
        }
        return Optional.ofNullable(nearest);
    }

    /**
     * The bee strikes the player's mob, dealing its damage, and kills the mob if that takes the last
     * of its health. Nothing happens if the mob is not spawned or the bee cannot damage it.
     *
     * @return whether the strike killed the mob
     */
    public boolean hit(BeeSwarmPlayer simulatorPlayer, Mob mob, Bee bee) {
        MobEntity entity = mob.getEntity();
        if (entity == null || !canDamage(bee, mob)) {
            return false;
        }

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
        despawn(mob);
        mob.setHealth(0);
        mob.setRespawnAt(System.currentTimeMillis() + mob.getRespawnInterval().toMillis());

        rewardService.reward(mob.getRewards(), simulatorPlayer);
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

}
