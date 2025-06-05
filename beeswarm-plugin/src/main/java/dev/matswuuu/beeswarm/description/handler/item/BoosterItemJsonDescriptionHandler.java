package dev.matswuuu.beeswarm.description.handler.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.item.booster.BoosterItem;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterItemJsonDescriptionHandler implements JsonDescriptionHandler {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(BoosterItem.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var duration = Duration.parse(jsonObject.get("duration").getAsString()).toMillis();
        var stringDuration = TimeFormatter.ofMilliseconds(duration)
                .with(TimeFormatter.TimeField.HOUR)
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .get();
        var buff = jsonObject.get("buff").getAsString();
        var value = jsonObject.get("value").getAsFloat();

        var characteristics = statService.getCharacteristics(Map.of(buff, value), true);
        characteristics.addLast(I18n.of(I18N.BEESWARM_BUFF_DURATION, I18N.BEESWARM_USER_STATS_DURATION, stringDuration));
        return characteristics;
    }

}
