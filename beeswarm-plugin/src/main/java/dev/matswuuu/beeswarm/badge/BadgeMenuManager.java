package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeMenuManager {

    BadgeService badgeService;
    List<Badge> badges;

    public void sendBadges(User user) {
        var sortedBadges = new ArrayList<>(user.getBadges().values());
        var comparator = Comparator.comparing(o -> {
            var badgeData = (BadgeData) o;
            return badges.indexOf((badgeService.getBadge(badgeData.getName())));
        });
        sortedBadges.sort(comparator);

        ModTransferManager.get().send("bss:add-badges", user, sortedBadges);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        var map = user.getBadges().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getCompleted()));

        ModTransferManager.get().send("bss:update-badges", user, map);
    }

}
