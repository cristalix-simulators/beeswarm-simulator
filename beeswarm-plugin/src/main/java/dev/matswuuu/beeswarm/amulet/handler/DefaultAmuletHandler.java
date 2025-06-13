package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import org.springframework.stereotype.Component;

import java.util.Map;

public class DefaultAmuletHandler implements AmuletHandler {

    @Override
    public boolean match(Map<AmuletDefinition, Double> amulets) {
        return true;
    }

    @Override
    public AmuletDefinition getRandom(User gamePlayer, Map<AmuletDefinition, Double> amulets) {
        return new ProbabilityMap<>(amulets).get();
    }

}
