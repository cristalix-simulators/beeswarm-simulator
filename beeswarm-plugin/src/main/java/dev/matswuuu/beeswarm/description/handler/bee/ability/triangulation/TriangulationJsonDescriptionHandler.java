package dev.matswuuu.beeswarm.description.handler.bee.ability.triangulation;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.triangulate.TriangulationAbility;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class TriangulationJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(TriangulationAbility.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var duration = jsonObject.get("duration").getAsDouble();
        var pollen = jsonObject.get("pollen").getAsInt();
        var pollenPerLevel = jsonObject.get("pollenPerLevel").getAsInt();
        return I18n.of(descriptionKey, Utils.formatNumber(duration), pollen, pollenPerLevel);
    }

}
