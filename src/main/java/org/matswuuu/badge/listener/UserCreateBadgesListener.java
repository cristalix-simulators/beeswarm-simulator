package org.matswuuu.badge.listener;

import dev.matswuuu.event.gameplayer.GamePlayerCreateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.badge.BadgeService;
import org.matswuuu.badge.data.Badge;
import org.matswuuu.badge.data.BadgeData;
import org.matswuuu.badge.data.BadgeType;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserCreateBadgesListener implements Listener {

    Map<String, Badge> badges;

    @EventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var user = event.getGamePlayer();
        var map = user.getBadges();
        for (var badge : badges.values()) {
            var name = badge.getName();
            map.put(name, new BadgeData(name, BadgeType.CADET));
        }
    }

}
