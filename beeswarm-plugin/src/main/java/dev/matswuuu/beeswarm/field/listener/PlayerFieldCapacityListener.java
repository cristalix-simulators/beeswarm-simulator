package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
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
        var userStats = user.getStats();
        var fieldMultiplier = userStats.get(Stats.valueOf(fieldColor + "_FIELD_CAPACITY"));
        new UserStatsChangeEvent(user,
                Map.of(Stats.CAPACITY_MULTIPLIER, fieldMultiplier), event.isIntersect() ? 1 : -1).callEvent();
    }

}
