package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserCreateBadgesListener implements Listener {

    List<Badge> badges;

    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var map = event.getGamePlayer().getBadges();
        for (var badge : badges) {
            var name = badge.getName();
            map.put(name, new BadgeData(name, BadgeType.JUNIOR));
        }
    }

}
