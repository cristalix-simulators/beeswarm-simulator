package dev.matswuuu.simulator.beeswarm.event.viciousbee.player;

import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.event.player.StatisticsKey;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ViciousBeeStatisticsKey {

    public static final StatisticsKey DAMAGE_DEALT = new StatisticsKey(
            "damage-dealt",
            SimulatorI18n.of(BeeSwarmI18n.VICIOUS_BEE_STATISTICS_DAMAGE_DEALT),
            BigNumber::getFormattedWithDots
    );

}
