package dev.matswuuu.beeswarm.badge.listener;

import dev.matswuuu.beeswarm.badge.configuration.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.configuration.BadgeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeBadgeListener {

    List<Badge> badges;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var map = user.getBadges();

        for (var badge : badges) {
            var name = badge.name();
            var badgeData = map.computeIfAbsent(name, _ -> new BadgeData(name, BadgeType.JUNIOR));

            var type = badgeData.getType();
            if (type != BadgeType.JUNIOR) {
                var value = badge.buffValues().get(type.ordinal() - 1);
                StatUtil.merge(user, badge.buff(), value);
            }
        }
    }

}
