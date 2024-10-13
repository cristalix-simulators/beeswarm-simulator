package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.attribute.description.Describable;
import dev.matswuuu.beeswarm.attribute.description.Described;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLink;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glob extends AbstractAbility {

    int radius;

    @Described(clazz = Glob.class)
    public static class Describing implements Describable {

        @Override
        public String getI18nDescription(JsonObject jsonObject) {
            var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                    jsonObject.get("name").getAsString());
            var radius = jsonObject.get("radius").getAsInt();

            return I18n.of(descriptionKey, radius);
        }

    }

}
