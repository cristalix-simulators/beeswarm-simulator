package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

@Component
public class ShellAmuletHandler implements AmuletHandler {

    private static final double MULTIPLIER = 1.7;

    @Override
    public boolean match(Map<AmuletDefinition, Double> amulets) {
        return amulets.keySet().stream()
                .allMatch(amuletDefinition -> amuletDefinition.getType().equals("SHELL"));
    }

    @Override
    public AmuletDefinition getRandom(User gamePlayer, Map<AmuletDefinition, Double> amulets) {
        var m = new HashMap<String, AmuletDefinition>();
        var tree = new TreeMap<Double, AmuletDefinition>();
        for (var e : amulets.entrySet()) {
            var definition = e.getKey();

            m.put(definition.getName(), definition);
            tree.put(e.getValue(), definition);
        }

        var amulet = gamePlayer.getAmulets().get("SHELL");
        double minProbability;
        if (amulet == null) {
            minProbability = 0;
        } else {
            var amuletDefinition = m.get(amulet.getName());
            minProbability = amulets.get(amuletDefinition);
        }

        var next = tree.higherKey(minProbability);
        if (next == null) {
            return tree.get(minProbability);
        } else {
            var maxProbability = (next - minProbability) * MULTIPLIER;
            var probability = RandomUtils.nextDouble(minProbability, maxProbability);
            return tree.get(probability);
        }
    }

}
