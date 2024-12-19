package dev.matswuuu.beeswarm.service.description.bee.ability.goo.glob;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.goo.Glob;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class GlobDescriptionService implements DescriptionService {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(Glob.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var radius = jsonObject.get("radius").getAsInt();
        return I18n.of(descriptionKey, radius);
    }

}
