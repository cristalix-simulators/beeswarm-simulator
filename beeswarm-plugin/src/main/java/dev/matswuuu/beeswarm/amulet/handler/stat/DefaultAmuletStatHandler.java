package dev.matswuuu.beeswarm.amulet.handler.stat;

import com.google.common.collect.Maps;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DefaultAmuletStatHandler implements AmuletStatHandler {

    private Collection<AmuletDefinition.Buff> randomize(List<AmuletDefinition.Buff> buffs, int amount) {
        var list = new ArrayList<>(buffs);
        Collections.shuffle(list);
        var selectedBuffs = new HashSet<>(list.subList(0, amount));
        var additionalBuffs = buffs.stream()
                .filter(buff -> RandomUtils.nextDouble(0, 1) <= buff.getProbability())
                .toList();
        selectedBuffs.addAll(additionalBuffs);
        return selectedBuffs;
    }

    private float format(double value) {
        if (value == 0) return 0.01F;
        if (value > -0.01 && value < 0.01) value = value / Math.abs(value) * 0.01;
        return (int) (value * 100) / 100F;
    }

    private Map<String, Float> getBuffs(List<AmuletDefinition.Buff> buffs, int amount,
                                        int negativeCount) {
        var randomBuffs = randomize(buffs, amount);
        var negative = 0;

        var map = new HashMap<String, Float>();
        for (var buff : randomBuffs) {
            var min = negative >= negativeCount ? Math.max(0, buff.getMin()) : buff.getMin();
            var max = buff.getMax();
            var value = min >= max ?
                    max : format(min + RandomUtils.nextDouble(0, max - min));
            if (value < 0) negative++;
            map.put(buff.getName(), value);
        }

        return map;
    }

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition) {
        var oldAmulet = gamePlayer.getEquipment(amuletDefinition.getKey());
        var buffs = amuletDefinition.getBuffs();
        var buffsAmount = amuletDefinition.getBuffsAmount();
        var negativeCount = oldAmulet == null ? 0 : (int) (buffsAmount * 0.35);
        return getBuffs(buffs, buffsAmount, negativeCount);
    }

}
