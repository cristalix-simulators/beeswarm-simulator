package dev.matswuuu.beeswarm.description.handler.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateBoosterItemJsonDescriptionHandler implements JsonDescriptionHandler {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(DonateBoosterItem.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var duration = Duration.parse(jsonObject.get("duration").getAsString()).toMillis();
        var stringDuration = TimeFormatter.ofMilliseconds(duration)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        var statName = jsonObject.get("buff").getAsString();
        var value = jsonObject.get("value").getAsFloat();
        var stat = statService.getStat(statName, value);

        var list = new ArrayList<String>();
        list.add(I18n.of(I18N.BEESWARM_ITEM_DONATE_BOOSTER_STAT, stat.getLocalizedName(), value));
        list.add(I18n.of(I18N.BEESWARM_BUFF_DURATION, I18N.BEESWARM_USER_STATS_DURATION, stringDuration));
        return list;
    }

}
