package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.configuration.Badge;
import dev.matswuuu.beeswarm.data.badge.BadgeRank;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.guide.GuideService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeService {

    BeeSwarmGamePlayerService playerService;
    GuideService guideService;
    @Getter
    List<Badge> badges;

    public Badge getBadge(String name) {
        return badges.stream()
                .filter(v -> v.name().equals(name))
                .findFirst()
                .orElse(null);
    }

    public Badge getBadge(BadgeData badgeData) {
        return getBadge(badgeData.getName());
    }

    private boolean updateBadgeState(BadgeData badgeData) {
        var badge = getBadge(badgeData.getName());
        var index = badgeData.getType().ordinal();
        var values = badge.requirementValues();

        if (values.size() == index) {
            badgeData.setState(QuestState.FINISHED);
            return false;
        }

        if (badgeData.getCompleted() >= values.get(index)) {
            badgeData.setState(QuestState.COMPLETED);
            return true;
        }

        return false;
    }

    private BadgeData nextBadge(BadgeData badgeData) {
        var currentOrdinal = badgeData.getType().ordinal();

        var values = BadgeRank.values();
        if (currentOrdinal == values.length - 1) {
            badgeData.setState(QuestState.FINISHED);
            return badgeData;
        }

        var nextType = values[currentOrdinal + 1];
        return new BadgeData(badgeData.getName(), nextType);
    }

    private void reward(User user, BadgeData badgeData) {
        var userBadges = user.getBadges();

        log.info("{} got reward for {}:{}",
                user.getId(), badgeData.getName(), badgeData.getType());

        guideService.completeRequirement(user, "complete-badge", 1);

        var name = badgeData.getName();
        var nextBadge = nextBadge(badgeData);
        userBadges.replace(name, nextBadge);

        var type = badgeData.getType();
        var badge = getBadge(name);
        var buff = badge.buff();
        var buffValues = badge.buffValues();

        var ordinal = type.ordinal();
        if (ordinal > 0) StatUtil.merge(user, buff, -buffValues.get(ordinal - 1));
        StatUtil.merge(user, buff, buffValues.get(ordinal));
        playerService.addItem(user, ItemName.TICKET, 10);
    }

    public void completeBadges(User user, QuestRequirement requirement, Map<String, Double> map) {
        for (var badgeData : user.getBadges().values()) {
            var badge = getBadge(badgeData);
            if (badge.requirement() != requirement) continue;

            for (var e : map.entrySet()) {
                if (e.getKey().equals(badge.requirementValue())) {
                    badgeData.setCompleted(Math.max(0, badgeData.getCompleted() + e.getValue()));
                    if (updateBadgeState(badgeData)) reward(user, badgeData);
                }
            }
        }
    }

}
