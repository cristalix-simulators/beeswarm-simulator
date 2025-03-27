package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DefaultAmuletHandler implements AmuletHandler {

    private List<AmuletDefinition.Buff> randomize(List<AmuletDefinition.Buff> buffs) {
        buffs = new ArrayList<>(buffs);
        Collections.shuffle(buffs);
        return buffs;
    }

    private float format(double value) {
        if (value == 0) return 0.01F;
        if (value > -0.01 && value < 0.01) value = value / Math.abs(value) * 0.01;
        return (int) (value * 100) / 100F;
    }

    private Map<String, Float> getBuffs(List<AmuletDefinition.Buff> buffs, double amount,
                                        double total, int negativeCount) {
        if (amount >= buffs.size()) return Map.of();
        buffs = randomize(buffs);

        var map = new HashMap<String, Float>();
        for (int i = 0; i < amount; i++) {
            var buff = buffs.get(i);
            var min = negativeCount >= total * 0.35 ? 0 : buff.min();
            var max = buff.max();
            var value = min >= max ?
                    max :
                    format(min + RandomUtils.nextDouble(0, max - min));
            if (value < 0) negativeCount++;
            map.put(buff.name(), value);
        }

        return map;
    }

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition) {
        var oldAmulet = gamePlayer.getAmulets().get(amuletDefinition.getType());
        var guaranteedBuffs = amuletDefinition.getGuaranteedBuffs();
        var possibleBuffs = amuletDefinition.getPossibleBuffs();

        var guaranteedAmount = Math.ceil(guaranteedBuffs.size() / 2D);
        var possibleAmount = amuletDefinition.getBuffsAmount();
        var total = guaranteedAmount + possibleAmount;
        var negativeCount = oldAmulet == null ? Integer.MAX_VALUE : 0;

        return new HashMap<>(){{
            putAll(getBuffs(guaranteedBuffs, guaranteedAmount, total, negativeCount));
            putAll(getBuffs(possibleBuffs, possibleAmount, total, negativeCount));
        }};
    }

}
