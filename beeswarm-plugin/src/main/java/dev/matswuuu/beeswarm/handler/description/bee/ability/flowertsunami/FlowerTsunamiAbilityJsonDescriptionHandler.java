package dev.matswuuu.beeswarm.handler.description.bee.ability.flowertsunami;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.flowertsunami.FlowerTsunamiAbility;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.List;

@Component
public class FlowerTsunamiAbilityJsonDescriptionHandler implements JsonDescriptionHandler {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.#");

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(FlowerTsunamiAbility.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var baseRadius = jsonObject.get("baseRadius").getAsInt();
        var radiusPerLevel = jsonObject.get("radiusPerLevel").getAsDouble();
        var baseDuration = jsonObject.get("baseDuration").getAsDouble();
        var durationPerLevel = jsonObject.get("durationPerLevel").getAsDouble();

        return I18n.of(descriptionKey,
                DECIMAL_FORMAT.format(baseRadius),
                DECIMAL_FORMAT.format(radiusPerLevel),
                DECIMAL_FORMAT.format(baseDuration),
                DECIMAL_FORMAT.format(durationPerLevel)
        );
    }

}
