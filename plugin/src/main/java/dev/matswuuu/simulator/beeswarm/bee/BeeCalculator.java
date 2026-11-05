package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BeeCalculator {

    private static final int XP_PER_LEVEL = 1000;

    /**
     * The bee's level: {@code floor(bee.xp / 1000)}.
     */
    public int level(BeeSwarmPlayer simulatorPlayer, Bee bee) {
        return level(simulatorPlayer, bee.getXp());
    }

    /**
     * The level a bee with {@code xp} would have: {@code floor(xp / 1000)}.
     */
    public int level(BeeSwarmPlayer simulatorPlayer, BigNumber xp) {
        return xp.divide(XP_PER_LEVEL).floor().atLeast(new BigNumber(1)).toInt();
    }

    /**
     * The total xp a bee needs to reach {@code level}: the inverse of {@link #level},
     * so {@code level * 1000}, and zero for level 1 and below since every bee starts there.
     */
    public BigNumber levelXp(int level) {
        if (level <= 1) {
            return BigNumber.ZERO;
        }
        return new BigNumber(level).multiply(new BigNumber(XP_PER_LEVEL));
    }

}
