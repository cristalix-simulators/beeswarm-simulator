package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.badge.BadgeService;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeBadgesListener implements Listener {

    UserRepository userRepository;
    BadgeService badgeService;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var badgeData : user.getBadges().values()) {
            if (badgeData.getType() != BadgeType.CADET) {
                var badge = badgeService.getBadge(badgeData.getName());
                var ordinal = badgeData.getType().ordinal() - 1;
                userRepository.changeStats(user,
                        badge.getBuff(), badge.getBuffValues().get(ordinal));
            }
        }
    }

}
