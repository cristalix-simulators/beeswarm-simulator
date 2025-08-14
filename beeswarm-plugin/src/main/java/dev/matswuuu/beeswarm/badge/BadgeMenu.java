package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.badge.payload.BadgeMenuOpenPayload;
import dev.matswuuu.beeswarm.data.badge.BadgeData;
import dev.matswuuu.beeswarm.data.badge.BadgeRank;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeMenu {

    BadgeService badgeService;
    MessageService messageService;

    private int getNextOrdinal(BadgeRank type) {
        var values = BadgeRank.values();
        if (type == BadgeRank.JUNIOR) return 0;
        else if (type == values[values.length - 1]) return -1;
        else return type.ordinal();
    }

    private BadgeData getData(dev.matswuuu.beeswarm.badge.data.BadgeData data) {
        var badge = badgeService.getBadge(data);
        var rank = data.getType();
        var ordinal = getNextOrdinal(rank);
        var buffValue = ordinal == -1 ? badge.buffValues().getLast() : badge.buffValues().get(ordinal);
        var required = ordinal == -1 ? -1 : badge.requirementValues().get(ordinal);

        return BadgeData.builder()
                .name(data.getName())
                .imagePath(badge.imagePath())
                .buff(badge.buff())
                .buffValue(buffValue)
                .completed((long) data.getCompleted())
                .required((long) required)
                .rank(rank)
                .build();
    }

    public void open(User gamePlayer) {
        var comparator = Comparator.comparing(o ->
                badgeService.getBadges().indexOf((badgeService.getBadge((dev.matswuuu.beeswarm.badge.data.BadgeData) o))));
        var badges = gamePlayer.getBadges().values().stream()
                .sorted(comparator)
                .map(this::getData)
                .toList();
        var payload = new BadgeMenuOpenPayload(badges);
        messageService.send(gamePlayer, MessageChannel.BADGES_MENU_OPEN, payload);
    }

}
