package dev.matswuuu.beeswarm.handler.amulet;

import dev.matswuuu.beeswarm.configuration.amulet.AmuletDefinition;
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

    private Map<String, Float> getBuffs(List<AmuletDefinition.Buff> buffs, double amount) {
        buffs = randomize(buffs);

        var map = new HashMap<String, Float>();
        var negativeCount = 0;
        for (int i = 0; i < amount; i++) {
            var buff = buffs.get(i);
            var min = negativeCount >= amount * 0.35 ? 0 : buff.min();
            var max = buff.max();
            var value = min >= max ?
                    max :
                    (int) (min + RandomUtils.nextDouble(0, max - min) * 100) / 100F;
            if (value < 0) negativeCount++;
            map.put(buff.name(), value);
        }

        return map;
    }

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition) {
        var guaranteedBuffs = amuletDefinition.getGuaranteedBuffs();
        var possibleBuffs = amuletDefinition.getPossibleBuffs();

        var buffs = new HashMap<String, Float>();
        buffs.putAll(getBuffs(guaranteedBuffs, Math.ceil(guaranteedBuffs.size() / 2D)));
        buffs.putAll(getBuffs(possibleBuffs, amuletDefinition.getBuffsAmount()));
        return buffs;
    }

}
