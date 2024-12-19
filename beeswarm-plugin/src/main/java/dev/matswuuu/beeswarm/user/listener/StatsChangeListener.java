package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StatsChangeListener {

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onUserStatNameChange(UserStatsChangeEvent event) {
        var userStatMap = event.getGamePlayer().getStatMap();
        var multiplier = event.getMultiplier();
        for (var e : event.getStatName().entrySet())
            userStatMap.get(e.getKey()).sum(e.getValue() * multiplier);
    }

}
