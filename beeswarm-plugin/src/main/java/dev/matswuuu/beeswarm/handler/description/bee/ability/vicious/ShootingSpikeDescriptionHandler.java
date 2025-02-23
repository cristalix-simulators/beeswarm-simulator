package dev.matswuuu.beeswarm.handler.description.bee.ability.vicious;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.handler.description.DescriptionHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.vicious.Impale;
import dev.matswuuu.beeswarm.hive.bee.ability.vicious.ShootingSpike;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class ShootingSpikeDescriptionHandler implements DescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(ShootingSpike.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var spikes = jsonObject.get("spikes").getAsInt();
        var radius = jsonObject.get("radius").getAsInt();
        var slowDuration = jsonObject.get("slowDuration").getAsInt();
        var minDamage = jsonObject.get("minDamage").getAsInt();
        var maxDamage = jsonObject.get("maxDamage").getAsInt();
        return I18n.of(descriptionKey, spikes, radius, slowDuration, minDamage, maxDamage);
    }

}
