package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gives every player their own copy of each configured mob and spawns it for them while they are in
 * its spawn zone. Only the player can see their copy.
 *
 * <p>The zone listeners are registered once, when the service is created: a config reload does not
 * add or remove spawn zones.
 */
public class MobService {

    private final ConfigSupplier<MobConfig> mobConfig;
    private final SimulatorWorldService worldService;

    /**
     * Registers a zone listener for the spawn zone of each configured mob.
     *
     * @throws IllegalStateException if a spawn zone does not exist
     */
    public MobService(ConfigSupplier<MobConfig> mobConfig,
                      SimulatorWorldService worldService,
                      ZoneIntersectionService zoneIntersectionService) {
        this.mobConfig = mobConfig;
        this.worldService = worldService;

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
     * maximum health. Loaded mobs that are no longer configured are dropped.
     */
    public void initMobs(BeeSwarmPlayer simulatorPlayer) {
        Map<String, Mob> loaded = new HashMap<>(simulatorPlayer.getMobs());
        simulatorPlayer.getMobs().clear();
        for (MobDefinition definition : mobConfig.get().getMobs()) {
            Mob mob = createMob(definition);
            mob.setHealth(getInitialHealth(mob, loaded.get(mob.getId())));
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
     * Spawns the player's mob at its spawn point, unless it is already spawned. A mob with {@link Mob#isSaveHealth()} keeps its health, unless it is dead;
     * any other spawns with its maximum health.
     */
    public void spawn(BeeSwarmPlayer simulatorPlayer, Mob mob) {
        if (mob.getEntity() != null) {
            return;
        }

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

}
