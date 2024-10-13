package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.attribute.description.Describable;
import dev.matswuuu.beeswarm.attribute.description.Described;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class TokenLink extends AbstractAbility {

    @Described(clazz = TokenLink.class)
    public static class Describing implements Describable {

        @Override
        public String getI18nDescription(JsonObject jsonObject) {
            var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                    jsonObject.get("name").getAsString());
            return I18n.of(descriptionKey);
        }

    }

}
