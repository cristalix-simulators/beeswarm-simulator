package dev.matswuuu.beeswarm.amulet.handler;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Map;

public interface AmuletHandler {

    Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition);

}
