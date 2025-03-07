package dev.matswuuu.beeswarm.handler.description.bee.ability.goo.gumdrop;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.goo.GumdropBarrage;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class GumdropBarrageJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(GumdropBarrage.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var amount = jsonObject.get("amount").getAsInt();
        var radius = jsonObject.get("radius").getAsInt();
        return I18n.of(descriptionKey, amount, radius);
    }

}
