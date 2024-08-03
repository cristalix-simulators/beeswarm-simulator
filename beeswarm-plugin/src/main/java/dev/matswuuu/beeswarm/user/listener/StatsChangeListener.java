package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.PermissionService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StatsChangeListener implements Listener {

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onUserStatsChange(UserStatsChangeEvent event) {
        var userStats = event.getGamePlayer().getStats();
        var multiplier = event.getMultiplier();
        for (var e : event.getStats().entrySet())
            userStats.merge(e.getKey(), e.getValue() * multiplier, Double::sum);
    }

}
