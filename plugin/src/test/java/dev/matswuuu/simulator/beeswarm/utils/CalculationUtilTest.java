package dev.matswuuu.simulator.beeswarm.utils;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatHolder;
import dev.matswuuu.simulator.stat.StatNormalizer;
import dev.matswuuu.simulator.stat.StatProvider;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculationUtilTest {

    private static final double EPSILON = 1e-9;

    /** Returns the scripted value for a stat name, and 0.0 for anything not scripted. */
    private static final class FixedHolder implements StatHolder {

        private final Map<String, Double> values;

        FixedHolder(Map<String, Double> values) {
            this.values = values;
        }

        @Override
        public void registerStat(Stat stat) {
        }

        @Override
        public void registerStatProvider(StatProvider statProvider) {
        }

        @Override
        public void setStatNormalizer(StatNormalizer normalizer) {
        }

        @Override
        public BigNumber getStatValue(String statName) {
            return new BigNumber(values.getOrDefault(statName, 0.0));
        }

    }

    /**
     * Crits are rolled with {@code roll <= chance}, so a roll of 0.0 always fires against a
     * chance of 0.0 and a roll of 0.9 never does. That makes the sequence below exact.
     */
    private static final class ScriptedRandom extends Random {

        private final double[] rolls;
        private int index;

        ScriptedRandom(double... rolls) {
            this.rolls = rolls;
        }

        @Override
        public double nextDouble() {
            return rolls[Math.min(index++, rolls.length - 1)];
        }

    }

    private static FixedHolder critStats(double chance, double power) {
        return new FixedHolder(Map.of(
                BeeStatNames.CRITICAL_CHANCE, chance,
                BeeStatNames.CRITICAL_POWER, power,
                BeeStatNames.SUPER_CRITICAL_CHANCE, chance,
                BeeStatNames.SUPER_CRITICAL_POWER, power));
    }

    @Test
    void multipliersCompose() {
        BigNumber result = CalculationUtil.applyMultipliers(
                critStats(0, 0), new BigNumber(10.0), List.of(2.0, 3.0));
        assertEquals(60.0, result.toDouble(), EPSILON);
    }

    /**
     * {@code BigNumber} arithmetic mutates the receiver, so the input has to be copied. This
     * pins that the caller's value survives the call.
     */
    @Test
    void noMultipliersLeavesValueUnchanged() {
        BigNumber value = new BigNumber(10.0);
        BigNumber result = CalculationUtil.applyMultipliers(critStats(0, 0), value, List.of());

        assertEquals(10.0, result.toDouble(), EPSILON);
        assertEquals(10.0, value.toDouble(), EPSILON);
    }

    @Test
    void critLeavesValueAloneWhenBothRollsFail() {
        BigNumber result = CalculationUtil.crit(
                new ScriptedRandom(0.5), critStats(0.0, 1.0), new BigNumber(10.0));
        assertEquals(10.0, result.toDouble(), EPSILON);
    }

    /** A double crit is {@code v * (1 + P) * (1 + SP)}, not {@code v + P + SP}. */
    @Test
    void superCritStacksMultiplicativelyNotAdditively() {
        // Both rolls are 0.0 and both chances are 0.0, so both crits fire at power 1.0:
        // 10 + 10 * 1 = 20, then 20 + 20 * 1 = 40.
        BigNumber result = CalculationUtil.crit(
                new ScriptedRandom(0.0), critStats(0.0, 1.0), new BigNumber(10.0));
        assertEquals(40.0, result.toDouble(), EPSILON);
    }

    /**
     * A crit adds {@code value * power} to the value it started from, so power 2.0 on 10
     * gives 30. {@code BigNumber.multiply} mutates its receiver, so the naive
     * {@code value.add(value.multiply(power))} would yield {@code 2 * value * power} = 40
     * instead. The bonus term needs its own copy.
     */
    @Test
    void critAddsValueTimesPowerNotTwiceIt() {
        // The first roll fires the crit; the second (0.9) misses the super crit.
        BigNumber result = CalculationUtil.crit(
                new ScriptedRandom(0.0, 0.9), critStats(0.0, 2.0), new BigNumber(10.0));
        assertEquals(30.0, result.toDouble(), EPSILON);
    }

    @Test
    void critNeverReturnsNegative() {
        BigNumber result = CalculationUtil.crit(
                new ScriptedRandom(0.0, 0.9), critStats(0.0, -5.0), new BigNumber(10.0));
        assertEquals(0.0, result.toDouble(), EPSILON);
    }

}
