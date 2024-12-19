package dev.matswuuu.beeswarm.service.bee.ability.impale;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Service;

@Service
public class ImpaleDescriptionService implements DescriptionService {

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var damagePercent = (int) (jsonObject.get("damagePercent").getAsDouble() * 100);
        var maxDamage = jsonObject.get("maxDamage").getAsInt();

        return I18n.of(descriptionKey, damagePercent, maxDamage);
    }

}
