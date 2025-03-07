package dev.matswuuu.beeswarm.handler.description.item.usable;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class FieldBoostItemJsonDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(FieldBoostItem.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var characteristics = new ArrayList<String>();

        var percent = jsonObject.get("percent").getAsFloat();
        characteristics.addFirst(I18n.of(
                I18N.BEESWARM_BUFF, I18N.BEESWARM_USER_STATS_FIELD_POLLEN, Utils.formatNumber(percent * 100)));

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
