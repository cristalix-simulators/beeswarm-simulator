package dev.matswuuu.simulator.beeswarm.utils;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.StatHolder;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.Random;

/**
 * The pollen -> honey arithmetic, on top of the platform's stat system.
 *
 * <p>The monolith's {@code CalculationUtil.calculate} multiplied a value by named stats and then
 * by plain multipliers, flooring at zero. Only the second half has no platform equivalent:
 * {@link StatHolder#calculate(BigNumber, String...)} already covers the first, so
 * {@code dev.matswuuu.beeswarm.data.stat.StatMap} and its siblings were not ported.
 *
 * <p><b>{@code BigNumber} arithmetic mutates the receiver</b> - {@code multiply}, {@code add} and
 * friends return {@code this} - so every entry point copies its argument and every product that
 * has to survive a later mutation gets its own copy. Skipping that silently doubles rather than
 * adds.
 */
@UtilityClass
public class CalculationUtil {

    /**
     * Applies plain multipliers in order, left to right.
     *
     * <p>There is no {@code StatHolder} parameter on purpose. Stat-name multipliers are
     * {@link StatHolder#calculate(BigNumber, String...)}, and taking both in one call - as the
     * monolith's single {@code calculate} did - is what made it impossible to see which half was
     * doing the work. Callers hold the player anyway.
     */
    public BigNumber applyMultipliers(BigNumber value, Collection<Double> multipliers) {
        BigNumber result = value.copy();
        for (Double multiplier : multipliers) {
            result = result.multiply(multiplier);
        }
        return result;
    }

    /**
     * Two independent crit rolls against {@code CRITICAL_*} and {@code SUPER_CRITICAL_*}. Each
     * adds {@code value * power} to the value it was handed, so the two stack multiplicatively:
     * a double crit is {@code v * (1 + P) * (1 + SP)}. The result is floored at zero, which is
     * reachable because a negative power stat takes the value below zero.
     *
     * <p>The {@code Random} is a parameter so the rolls are deterministic under test.
     */
    public BigNumber crit(Random random, StatHolder stats, BigNumber value) {
        BigNumber result = value.copy();
        result = rollCrit(random, stats, result,
                BeeStatNames.CRITICAL_CHANCE, BeeStatNames.CRITICAL_POWER);
        result = rollCrit(random, stats, result,
                BeeStatNames.SUPER_CRITICAL_CHANCE, BeeStatNames.SUPER_CRITICAL_POWER);
        return result.toDouble() < 0 ? new BigNumber(0) : result;
    }

    private static BigNumber rollCrit(Random random, StatHolder stats, BigNumber value,
                                      String chanceStat, String powerStat) {
        if (random.nextDouble() > stats.getStatValue(chanceStat).toDouble()) {
            return value;
        }
        // value.multiply(power) would mutate the value being credited, turning
        // "value + value * power" into "2 * value * power". The bonus needs its own copy.
        return value.add(value.copy().multiply(stats.getStatValue(powerStat)));
    }

}
