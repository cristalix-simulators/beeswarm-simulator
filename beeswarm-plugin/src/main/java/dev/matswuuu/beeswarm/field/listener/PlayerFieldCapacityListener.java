package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PlayerFieldCapacityListener {

    @GenericEventHandler
    public void onUserIntersectField(UserIntersectFieldEvent event) {
        var field = event.getField();
        var fieldColor = field.getFieldColor();
        if (!fieldColor.isHasMultiplierCapacityStat()) return;

        var user = event.getGamePlayer();
        var userStatName = user.getStatMap();
        var fieldMultiplier = userStatName.getValue(fieldColor + "_FIELD_CAPACITY");
        var stats = Map.of(StatName.CAPACITY_MULTIPLIER, fieldMultiplier);
        StatUtil.merge(user, stats, event.isIntersect() ? 1 : -1);
    }

}
