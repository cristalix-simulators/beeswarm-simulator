package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeMenuManager {

    BadgeManager badgeManager;
    List<Badge> badges;

    public void sendBadges(User user) {
        var sortedBadges = new ArrayList<>(user.getBadges().values());
        var comparator = Comparator.comparing(o ->
                badges.indexOf((badgeManager.getBadge((BadgeData) o))));
        sortedBadges.sort(comparator);

        ModTransferManager.get().send(ModTransferChannel.BADGES_ADD, user, sortedBadges);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        var args = new ArrayList<>();

        for (var badgeData : user.getBadges().values()) {
            var badge = badgeManager.getBadge(badgeData);
            var type = badgeData.getType();
            var ordinal = getNextOrdinal(type);

            args.addAll(List.of(
                    badge.getLocalizedName(),
                    (int) ((ordinal == -1 ?
                            badge.getBuffValues().getLast() : badge.getBuffValues().get(ordinal)) * 100),
                    badgeData.getCompleted(),
                    ordinal == -1 ? -1 : badge.getRequirementValues().get(ordinal),
                    type.getRank()
            ));
        }

        ModTransferManager.get().send(ModTransferChannel.BADGES_UPDATE, user, args.toArray());
    }

    private int getNextOrdinal(BadgeType type) {
        if (type == BadgeType.JUNIOR) return 0;
        else if (type == BadgeType.GRANDMASTER) return -1;
        else return type.ordinal();
    }

}
