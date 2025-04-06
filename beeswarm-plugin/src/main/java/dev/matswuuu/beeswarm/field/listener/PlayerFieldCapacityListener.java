package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.stat.StatName;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
public class PlayerFieldCapacityListener {

    @GenericEventHandler
    public void onUserIntersectField(UserIntersectFieldEvent event) {
        var gamePlayer = event.getGamePlayer();
        var statMap = gamePlayer.getStatMap();
        var field = event.getField();

        for (var e : field.getColors().entrySet()) {
            var fieldMultiplier = (float) (statMap.getValue(e.getKey().name() + "_FIELD_CAPACITY") * e.getValue() / 10);
            if (fieldMultiplier == 0) continue;

            var stats = Map.of(StatName.CAPACITY_MULTIPLIER, fieldMultiplier);
            StatUtil.merge(gamePlayer, stats, event.isIntersect() ? 1 : -1);
        }
    }

}
