package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TranslatableComponent;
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

        ModTransferManager.get().send("bss:update-badges", user, args.toArray());
    }

    private int getNextOrdinal(BadgeType type) {
        if (type == BadgeType.JUNIOR) return 0;
        else if (type == BadgeType.GRANDMASTER) return -1;
        else return type.ordinal();
    }

}
