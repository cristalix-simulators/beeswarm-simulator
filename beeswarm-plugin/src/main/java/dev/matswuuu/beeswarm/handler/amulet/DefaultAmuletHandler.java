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
        for (int i = 0; i < amount; i++) {
            var buff = buffs.get(i);
            var min = buff.min();
            var max = buff.max();
            var value = min >= max ?
                    max :
                    Math.round(RandomUtils.nextDouble(min, max) * 100F) / 100F;
            map.put(buff.name(), value);
        }

        return map;
    }

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amulet) {
        var guaranteedBuffs = amulet.getGuaranteedBuffs();
        var possibleBuffs = amulet.getPossibleBuffs();

        var buffs = new HashMap<String, Float>();
        buffs.putAll(getBuffs(guaranteedBuffs, Math.ceil(guaranteedBuffs.size() / 2D)));
        buffs.putAll(getBuffs(possibleBuffs, amulet.getBuffsAmount()));
        return buffs;
    }

}
