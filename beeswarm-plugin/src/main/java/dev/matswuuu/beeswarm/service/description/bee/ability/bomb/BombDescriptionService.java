package dev.matswuuu.beeswarm.service.description.bee.ability.bomb;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.ability.bomb.Bomb;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BombDescriptionService implements DescriptionService {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(Bomb.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var pollenAmount = jsonObject.get("pollenAmount");
        var pollenBlocks = (int) Math.sqrt(jsonObject.get("pollenBlocks").getAsInt());
        var maxAmount = jsonObject.get("maxAmount").getAsInt();
        var buffs = StatUtil.fromJson(jsonObject.get("buffs").getAsJsonObject());
        var joinedBuffs = I18nUtil.join(I18N.BEESWARM_UTIL_HYPHEN,
                statService.getCharacteristics(buffs, true));

        return I18n.of(descriptionKey, pollenAmount, pollenBlocks, maxAmount, joinedBuffs);
    }

}
