package dev.matswuuu.beeswarm.description.handler.bee.ability.bomb;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.bomb.Bomb;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class BombJsonDescriptionHandler implements JsonDescriptionHandler {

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
        var buffs = StatUtil.fromJson(jsonObject.get("buffs"));
        var joinedBuffs = I18nUtil.join(I18N.BEESWARM_UTIL_HYPHEN,
                StatUtil.getLocalized(buffs));

        return I18n.of(descriptionKey, pollenAmount, pollenBlocks, maxAmount, joinedBuffs);
    }

}
