package dev.matswuuu.beeswarm.service.bee.ability.beamstorm;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Service;

@Service
public class BeamStormDescriptionService implements DescriptionService {

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var baseAmount = jsonObject.get("baseAmount").getAsInt();

        return I18n.of(descriptionKey, baseAmount);
    }

}
