package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ArrayUtils;
import org.apache.logging.log4j.core.util.SetUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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

        ModTransferManager.get().send("bss:add-badges", user, sortedBadges);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        var args = new ArrayList<>();

        for (var badgeData : user.getBadges().values()) {
            var badge = badgeManager.getBadge(badgeData);
            var type = badgeData.getType();
            var ordinal = type.ordinal();

            args.addAll(List.of(
                    badgeData.getName(),
                    badge.getBuffValues().get(ordinal),
                    badgeData.getCompleted(),
                    badge.getRequirementValues().get(ordinal),
                    type.getRank()
            ));
        }

        ModTransferManager.get().send("bss:update-badges", user, args);
    }

}
