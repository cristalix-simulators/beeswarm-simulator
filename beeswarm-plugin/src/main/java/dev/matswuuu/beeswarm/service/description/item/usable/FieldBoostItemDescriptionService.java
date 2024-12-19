package dev.matswuuu.beeswarm.service.description.item.usable;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import dev.matswuuu.beeswarm.item.special.buffitem.BuffItem;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class FieldBoostItemDescriptionService implements DescriptionService {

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
