package dev.matswuuu.beeswarm.description.handler.bee.ability.heart;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.heartwave.HeartWaveAbility;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class HeartWaveJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(HeartWaveAbility.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var size = jsonObject.get("size").getAsInt();
        var bond = jsonObject.get("bond").getAsInt();
        return I18n.of(descriptionKey, size, bond);
    }

}
