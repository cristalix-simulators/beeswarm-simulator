package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PlayerFieldCapacityListener {

    @GenericEventHandler
    public void onUserIntersectField(UserIntersectFieldEvent event) {
        var gamePlayer = event.getGamePlayer();
        var statMap = gamePlayer.getStatMap();
        var field = event.getField();
        var multiplier = event.isIntersect() ? 1 : -1;

        for (var e : field.getColors().entrySet()) {
            var statName = e.getKey().name() + "_FIELD_CAPACITY";
            var fieldMultiplier = (float) (statMap.getValue(statName) * e.getValue() / 10);
            if (fieldMultiplier == 0) continue;

            var stats = Map.of(StatName.CAPACITY_MULTIPLIER, fieldMultiplier);
            StatUtil.merge(gamePlayer, stats, multiplier);
        }
    }

}
