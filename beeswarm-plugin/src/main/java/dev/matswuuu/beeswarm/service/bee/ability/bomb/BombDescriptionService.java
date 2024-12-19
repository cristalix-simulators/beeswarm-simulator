package dev.matswuuu.beeswarm.service.bee.ability.bomb;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BombDescriptionService implements DescriptionService {

    StatService statService;

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var pollenAmount = jsonObject.get("pollenAmount");
        var pollenBlocks = (int) Math.sqrt(jsonObject.get("pollenBlocks").getAsInt());
        var maxAmount = jsonObject.get("maxAmount").getAsInt();
        var buffs = ItemUtil.getBuffs(jsonObject.get("buffs").getAsJsonObject());
        var joinedBuffs = I18nUtil.join(I18N.BEESWARM_UTIL_HYPHEN,
                statService.getCharacteristics(buffs, true));

        return I18n.of(descriptionKey, pollenAmount, pollenBlocks, maxAmount, joinedBuffs);
    }

}
