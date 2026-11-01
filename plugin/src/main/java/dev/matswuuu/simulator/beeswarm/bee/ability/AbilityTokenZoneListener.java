package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionListener;
import dev.matswuuu.world.zone.WorldZone;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * The zone of an {@link AbilityToken}: it exists for the token's owner only, and collects the token
 * when they walk into it.
 */
public class AbilityTokenZoneListener extends ZoneIntersectionListener<BeeSwarmPlayer> {

    public static final String ZONE_NAME_PREFIX = "bss:ability-token:";

    private final String zoneName;
    private final UUID ownerId;
    private final Consumer<BeeSwarmPlayer> collector;

    /**
     * @param zone      named {@link #zoneName(UUID)} of the token
     * @param collector called with the owner when they enter the zone
     */
    public AbilityTokenZoneListener(WorldZone zone, String zoneName, UUID ownerId, Consumer<BeeSwarmPlayer> collector) {
        super(zone);
        this.zoneName = zoneName;
        this.ownerId = ownerId;
        this.collector = collector;
    }

    public static String zoneName(UUID tokenId) {
        return ZONE_NAME_PREFIX + tokenId;
    }

    @Override
    public String getZoneName() {
        return zoneName;
    }

    @Override
    public boolean isVisibleTo(BeeSwarmPlayer simulatorPlayer) {
        return simulatorPlayer.getId().equals(ownerId);
    }

    @Override
    public void onEnter(BeeSwarmPlayer simulatorPlayer) {
        collector.accept(simulatorPlayer);
    }

    @Override
    public void onExit(BeeSwarmPlayer simulatorPlayer) {
    }

}
