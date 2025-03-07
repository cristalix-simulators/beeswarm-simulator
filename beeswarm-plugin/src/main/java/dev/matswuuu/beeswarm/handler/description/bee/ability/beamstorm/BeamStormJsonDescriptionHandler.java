package dev.matswuuu.beeswarm.handler.description.bee.ability.beamstorm;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStorm;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class BeamStormJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(BeamStorm.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var baseAmount = jsonObject.get("baseAmount").getAsInt();
        var perLevel = jsonObject.get("perLevel").getAsInt();
        return I18n.of(descriptionKey, baseAmount, perLevel);
    }

}
