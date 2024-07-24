package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.ModTransfer;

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
