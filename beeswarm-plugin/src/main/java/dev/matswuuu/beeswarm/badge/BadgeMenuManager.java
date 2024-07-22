package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeMenuManager {

    BadgeService badgeService;
    List<Badge> badges;

    private List<BadgeData> sort(Collection<BadgeData> badgesData) {
        var sortedItems = new ArrayList<>(badgesData);
        var comparator = Comparator.comparing(o -> {
            var badgeData = (BadgeData) o;
            return badges.indexOf((badgeService.getBadge(badgeData.getName())));
        });
        sortedItems.sort(comparator);

        return sortedItems;
    }

    public void sendBadges(User user) {
        var outData = new AdvancedModTransfer();

        for (var badgeData : sort(user.getBadges().values())) {
            var name = badgeData.getName();
            var badge = badgeService.getBadge(name);
            outData.writeString(name)
                    .writeString(badge.getLocalizedName())
                    .writeInt(badgeData.getType().ordinal())
                    .writeLongCollection(badge.getRequirementValues())
                    .writeString(badge.getBuff().getName())
                    .writeDoubleCollection(badge.getBuffValues());
        }

        outData.send("bss:add_badges", user);
        updateBadges(user);
    }

    public void updateBadges(User user) {
        var outData = new AdvancedModTransfer();

        for (var e : user.getBadges().entrySet()) {
            var badge = e.getValue();
            outData.writeString(badge.getName()).writeDouble(badge.getCompleted());
        }

        outData.send("bss:update_badges", user);
    }

}
