package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.badge.BadgeManager;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeBadgesListener implements Listener {

    UserRepository userRepository;
    BadgeManager badgeManager;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var badgeData : user.getBadges().values()) {
            var type = badgeData.getType();
            if (type != BadgeType.JUNIOR) {
                var badge = badgeManager.getBadge(badgeData.getName());
                userRepository.changeStats(user,
                        badge.getBuff(), badge.getBuffValues().get(type.ordinal() - 1));
            }
        }
    }

}
