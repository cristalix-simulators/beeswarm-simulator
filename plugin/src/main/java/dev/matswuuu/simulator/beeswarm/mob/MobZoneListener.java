package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionListener;
import dev.matswuuu.world.zone.WorldZone;

import java.util.List;

/**
 * The spawn zone shared by one or more mobs: spawns the player's copies of them when the player
 * walks into it and despawns them when the player walks out of it.
 */
public class MobZoneListener extends ZoneIntersectionListener<BeeSwarmPlayer> {

    public static final String ZONE_NAME_PREFIX = "bss:mob:";

    private final String zoneName;
    private final List<String> mobIds;
    private final MobService mobService;

    /**
     * @param spawnZone the name {@code zone} was resolved from
     * @param mobIds    ids of the mobs whose spawn zone is {@code zone}
     */
    public MobZoneListener(String spawnZone, WorldZone zone, List<String> mobIds, MobService mobService) {
        super(zone);
        this.zoneName = ZONE_NAME_PREFIX + spawnZone;
        this.mobIds = List.copyOf(mobIds);
        this.mobService = mobService;
    }

    @Override
    public String getZoneName() {
        return zoneName;
    }

    @Override
    public void onEnter(BeeSwarmPlayer simulatorPlayer) {
        for (String mobId : mobIds) {
            simulatorPlayer.getMob(mobId).ifPresent(mob -> mobService.spawn(simulatorPlayer, mob));
        }
    }

    @Override
    public void onExit(BeeSwarmPlayer simulatorPlayer) {
        for (String mobId : mobIds) {
            simulatorPlayer.getMob(mobId).ifPresent(mobService::despawn);
        }
    }

}
