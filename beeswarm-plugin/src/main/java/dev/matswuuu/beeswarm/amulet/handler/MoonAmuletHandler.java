package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MoonAmuletHandler implements AmuletHandler {

    private static final float STEP = 10_000F;
    private static final float MAX = 200_000F;

    @Override
    public Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition) {
        var amuletType = amuletDefinition.getType();
        if (!amuletType.equalsIgnoreCase("MOON")) return Map.of();

        var amulet = gamePlayer.getAmulets().get(amuletType);
        if (amulet == null) return Map.of();

        var capacity = amulet.getStats().getOrDefault(StatName.CAPACITY, 0F);
        capacity += RandomUtils.nextInt(0, 70) <= 70 ? STEP : -STEP;
        capacity = Math.min(MAX, capacity);
        return Map.of(StatName.CAPACITY, capacity);
    }

}
