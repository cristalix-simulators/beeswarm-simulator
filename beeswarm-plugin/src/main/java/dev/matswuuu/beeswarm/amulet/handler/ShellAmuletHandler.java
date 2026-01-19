package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

@Component
public class ShellAmuletHandler implements AmuletHandler {

    private static final double MULTIPLIER = 0.7;

    @Override
    public boolean match(Map<AmuletDefinition, Double> amulets) {
        return amulets.keySet().stream()
                .allMatch(amuletDefinition -> amuletDefinition.getKey() == EquipmentKey.SHELL_AMULET);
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

        var amulet = gamePlayer.<Amulet>getEquipment(EquipmentKey.SHELL_AMULET);
        double maxProbability;
        if (amulet == null) {
            maxProbability = 1;
        } else {
            var amuletDefinition = m.get(amulet.getId());
            maxProbability = amulets.get(amuletDefinition);
        }

        var next = tree.lowerKey(maxProbability);
        if (next == null) {
            return tree.get(maxProbability);
        } else {
            var minProbability = next * MULTIPLIER;
            var probability = RandomUtils.nextDouble(minProbability, maxProbability);
            return tree.ceilingEntry(probability).getValue();
        }
    }

}
