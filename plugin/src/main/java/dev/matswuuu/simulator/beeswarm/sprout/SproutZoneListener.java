package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.world.zone.ZoneIntersectionListener;
import dev.matswuuu.world.zone.WorldZone;

import java.util.UUID;

/**
 * The field of a planted {@link Sprout}: shows the sprout's damage scoreboard to the players walking
 * onto the field and hides it from those walking off it, or from everyone left on it when the sprout
 * is removed.
 */
public class SproutZoneListener extends ZoneIntersectionListener<BeeSwarmPlayer> {

    public static final String ZONE_NAME_PREFIX = "bss:sprout:";

    private final String zoneName;
    private final SproutDamageScoreboard damageScoreboard;

    /**
     * @param zone the zone of the field the sprout grows on
     */
    public SproutZoneListener(WorldZone zone,
                              UUID sproutId,
                              SproutDamageScoreboard damageScoreboard) {
        super(zone);
        this.zoneName = ZONE_NAME_PREFIX + sproutId;
        this.damageScoreboard = damageScoreboard;
    }

    @Override
    public String getZoneName() {
        return zoneName;
    }

    @Override
    public void onEnter(BeeSwarmPlayer simulatorPlayer) {
        damageScoreboard.show(simulatorPlayer.getPlayer());
    }

    @Override
    public void onExit(BeeSwarmPlayer simulatorPlayer) {
        damageScoreboard.hide(simulatorPlayer.getPlayer());
    }

}
