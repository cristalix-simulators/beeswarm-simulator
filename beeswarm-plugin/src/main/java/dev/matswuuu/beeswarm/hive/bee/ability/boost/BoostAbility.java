package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.attribute.description.Describable;
import dev.matswuuu.beeswarm.attribute.description.Described;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class BoostAbility extends AbstractBoostAbility {

    @Described(clazz = BoostAbility.class)
    public static class Describing implements Describable {

        @Override
        public String getI18nDescription(JsonObject jsonObject) {
            var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                    jsonObject.get("name").getAsString());
            var maxAmount = jsonObject.get("maxAmount").getAsInt();
            var buffs = ItemUtil.getBuffs(jsonObject.get("buffs").getAsJsonObject());
            var joinedBuffs = I18nUtil.join(I18N.BEESWARM_UTIL_HYPHEN, ItemUtil.getCharacteristics(buffs, true));

            return I18n.of(descriptionKey, maxAmount, joinedBuffs);
        }

    }

}
