package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.RandomUtils;

import java.util.Map;
import java.util.Set;

@UtilityClass
public class CalculationUtil {

    public double calculate(User gamePlayer,
                            Map<String, Float> stats,
                            Iterable<String> gamePlayerStats,
                            Iterable<Double> multipliers,
                            double value) {
        var statMap = gamePlayer.getStatMap();

        for (var statName : gamePlayerStats) {
            var statValue = statMap.getValue(statName);
            statValue += stats.getOrDefault(statName, 0F);
            value *= statValue;
        }

        for (var multiplier : multipliers) {
            value *= multiplier;
        }

        return Math.max(0, value);
    }

    public double calculate(User gamePlayer,
                            Iterable<String> stats,
                            double value) {
        return calculate(gamePlayer, Map.of(), stats, Set.of(), value);
    }

    public double crit(User gamePlayer, double value) {
        var stats = gamePlayer.getStatMap();

        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.CRITICAL_CHANCE)) {
            value += value * stats.getValue(StatName.CRITICAL_POWER);
        }
        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.SUPER_CRITICAL_CHANCE)) {
            value += value * stats.getValue(StatName.SUPER_CRITICAL_POWER);
        }

        return Math.max(0, value);
    }

}
