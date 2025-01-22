package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class StatsChangeListener {

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onUserStatNameChange(UserStatsChangeEvent event) {
        var user = event.getGamePlayer();
        var stats = event.getStats();
        var multiplier = event.getMultiplier();
        StatUtil.merge(user, stats, multiplier);
    }

}
