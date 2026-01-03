package dev.matswuuu.beeswarm.amulet.handler.stat;

import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class MoonAmuletStatHandler implements AmuletStatHandler {

    private static final float STEP = 10_000F;
    private static final float MAX = 200_000F;
    private static final int PLUS_CHANCE = 70;

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition) {
        if (amuletDefinition.getKey() != EquipmentKey.MOON_AMULET) return Map.of();

        var amulet = gamePlayer.getEquipment(EquipmentKey.MOON_AMULET);
        if (amulet == null) return Map.of();

        var stat = amulet.getStats().get(StatName.CAPACITY);
        var capacity = stat == null ? 0 : stat.getValue();
        capacity += RandomUtils.nextInt(0, PLUS_CHANCE) <= PLUS_CHANCE ? STEP : -STEP;
        capacity = Math.min(MAX, capacity);
        return Map.of(StatName.CAPACITY, capacity);
    }

}
