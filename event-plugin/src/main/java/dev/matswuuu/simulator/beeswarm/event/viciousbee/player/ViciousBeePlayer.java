package dev.matswuuu.simulator.beeswarm.event.viciousbee.player;

import dev.matswuuu.simulator.event.player.EventPlayer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class ViciousBeePlayer extends EventPlayer {

    public ViciousBeePlayer(UUID id) {
        super(id);
        registerStatistics(ViciousBeeStatisticsKey.DAMAGE_DEALT);
    }

}
