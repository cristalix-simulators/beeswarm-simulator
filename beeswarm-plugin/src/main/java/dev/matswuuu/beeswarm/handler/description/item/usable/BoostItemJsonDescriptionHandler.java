package dev.matswuuu.beeswarm.handler.description.item.usable;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItem;
import dev.matswuuu.beeswarm.item.special.buffitem.BuffItem;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoostItemJsonDescriptionHandler implements JsonDescriptionHandler {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(BoostItem.class, BuffItem.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var buffs = StatUtil.fromJson(jsonObject.getAsJsonObject("buffs"));
        var characteristics = statService.getCharacteristics(buffs, true);

        var duration = jsonObject.get("duration").getAsDouble();
        var stringDuration = TimeFormatter.of(TimeUnit.SECONDS, (long) duration)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        characteristics.addLast(I18n.of(
                I18N.BEESWARM_BUFF_DURATION, I18N.BEESWARM_USER_STATS_DURATION, stringDuration));

        return characteristics;
    }

}
