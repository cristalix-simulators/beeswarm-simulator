package dev.matswuuu.beeswarm.handler.description.bee.ability.celebration.easter;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.hive.bee.ability.bearmorph.BearMorphAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.easterbunny.EasterBunnyAbility;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RequiredArgsConstructor
public class EasterBunnyJsonDescriptionHandler implements JsonDescriptionHandler {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(EasterBunnyAbility.class);
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        var descriptionKey = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(
                jsonObject.get("name").getAsString());
        var radius = jsonObject.get("radius").getAsDouble();
        var lifetime = jsonObject.get("lifetime").getAsLong() / 1_000;
        var lifetimePerLevel = jsonObject.get("lifetimePerLevel").getAsLong() / 1_000D;

        var bunnies = new ArrayList<>();
        for (var json : jsonObject.get("bunnies").getAsJsonArray()) {
            var obj = json.getAsJsonObject();
            var name = obj.get("type").getAsString().toLowerCase();
            name = "beeswarm.bee.ability.easter-bunny.%s".formatted(name);
            var buffs = StatUtil.fromJson(obj.get("buffs").getAsJsonObject());
            var joinedBuffs = I18nUtil.join(I18N.BEESWARM_UTIL_HYPHEN,
                    statService.getCharacteristics(buffs, true));

            bunnies.add(I18n.of(I18N.BEESWARM_BEE_ABILITY_EASTER_BUNNY_BUNNY_EFFECTS, name, joinedBuffs));
        }

        return I18n.of(descriptionKey, radius, lifetime, lifetimePerLevel, I18n.of(I18N.BEESWARM_UTIL_KEYS, bunnies.toArray()));
    }

}
