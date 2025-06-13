package dev.matswuuu.beeswarm.amulet.handler.stat;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Map;

public interface AmuletStatHandler {

    Map<String, Float> generate(User gamePlayer, AmuletDefinition amuletDefinition);

}
