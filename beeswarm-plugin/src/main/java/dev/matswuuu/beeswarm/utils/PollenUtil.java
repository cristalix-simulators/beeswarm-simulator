package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

@UtilityClass
public class PollenUtil {

    public double calculate(User gamePlayer,
                            Map<String, Float> stats,
                            Iterable<String> userStats,
                            Iterable<Double> multipliers,
                            double value) {
        var statMap = gamePlayer.getStatMap();

        for (var statName : userStats) {
            var statValue = statMap.get(statName).getValue();
            statValue += stats.getOrDefault(statName, 0F);
            value *= statValue;
        }

        for (var multiplier : multipliers) {
            value *= multiplier;
        }

        return value;
    }

    public double calculate(User gamePlayer,
                            Iterable<String> stats,
                            double value) {
        return calculate(gamePlayer, Map.of(), stats, Set.of(), value);
    }

}
