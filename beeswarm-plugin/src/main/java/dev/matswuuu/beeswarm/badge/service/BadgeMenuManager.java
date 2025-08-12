package dev.matswuuu.beeswarm.badge.service;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.badge.configuration.Badge;
import dev.matswuuu.beeswarm.badge.configuration.BadgeType;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeMenuManager {

    BadgeService badgeService;
    List<Badge> badges;

    public void sendBadges(User user) {
        var sortedBadges = new ArrayList<>(user.getBadges().values());
        var comparator = Comparator.comparing(o ->
                badges.indexOf((badgeService.getBadge((BadgeData) o))));
        sortedBadges.sort(comparator);

        ModTransferManager.get().send(MessageChannel.BADGES_ADD, user, sortedBadges);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        var args = new ArrayList<>();

        for (var badgeData : user.getBadges().values()) {
            var badge = badgeService.getBadge(badgeData);
            var type = badgeData.getType();
            var ordinal = getNextOrdinal(type);

            args.addAll(List.of(
                    badge.localizedName(),
                    (int) ((ordinal == -1 ?
                            badge.buffValues().getLast() : badge.buffValues().get(ordinal)) * 100),
                    badgeData.getCompleted(),
                    ordinal == -1 ? -1 : badge.requirementValues().get(ordinal),
                    type.getRank()
            ));
        }

        ModTransferManager.get().send(MessageChannel.BADGES_UPDATE, user, args.toArray());
    }

    private int getNextOrdinal(BadgeType type) {
        if (type == BadgeType.JUNIOR) return 0;
        else if (type == BadgeType.VALUES[BadgeType.VALUES.length - 1]) return -1;
        else return type.ordinal();
    }

}
