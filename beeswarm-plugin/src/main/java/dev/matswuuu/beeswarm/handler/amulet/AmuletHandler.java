package dev.matswuuu.beeswarm.handler.amulet;

import dev.matswuuu.beeswarm.configuration.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Map;

public interface AmuletHandler {

    Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition);

}
