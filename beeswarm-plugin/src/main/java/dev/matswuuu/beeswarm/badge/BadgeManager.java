package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeManager {

    ItemService itemService;
    UserRepository userRepository;
    List<Badge> badges;

    public Badge getBadge(String name) {
        return badges.stream()
                .filter(v -> v.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public Badge getBadge(BadgeData badgeData) {
        return getBadge(badgeData.getName());
    }

    private void updateBadgeState(BadgeData badgeData) {
        var badge = getBadge(badgeData.getName());
        var index = badgeData.getType().ordinal();
        var required = badge.getRequirementValues().get(index);
        if (badgeData.getCompleted() >= required)
            badgeData.setState(QuestState.COMPLETED);
    }

    private BadgeData nextBadge(BadgeData badgeData) {
        var currentOrdinal = badgeData.getType().ordinal();

        if (currentOrdinal == BadgeType.VALUES.length - 1) {
            badgeData.setState(QuestState.FINISHED);
            return badgeData;
        }

        var nextType = BadgeType.VALUES[currentOrdinal + 1];
        return new BadgeData(badgeData.getName(), nextType);
    }

    @MessageHandler("bss:reward_badge")
    private void reward(@Sender User user, String name) {
        var userBadges = user.getBadges();
        var badgeData = userBadges.get(name);
        if (badgeData.getState() != QuestState.COMPLETED) return;

        log.info("{} got reward for {}:{}",
                user.getId(), badgeData.getName(), badgeData.getType());

        var nextBadge = nextBadge(badgeData);
        userBadges.replace(name, nextBadge);

        var type = badgeData.getType();
        var ordinal = type.ordinal();
        var badge = getBadge(name);
        var buff = badge.getBuff();
        var buffValues = badge.getBuffValues();

        if (ordinal > 0) new UserStatsChangeEvent(user, buff, -buffValues.get(ordinal - 1), - 1).callEvent();

        new UserStatsChangeEvent(user, buff, buffValues.get(ordinal), 1).callEvent();
        userRepository.changeItemAmount(user, ItemName.TICKET, type.getTickets());
    }

    public void completeBadges(User user, QuestRequirement requirement, Map<String, Long> map) {
        for (var badgeData : user.getBadges().values()) {
            var badge = getBadge(badgeData);
            if (badge.getRequirement() != requirement ||
                    badgeData.getState() == QuestState.FINISHED) continue;

            for (var e : map.entrySet()) {
                if (e.getKey().equals(badge.getRequirementValue())) {
                    badgeData.setCompleted(badgeData.getCompleted() + e.getValue());
                    updateBadgeState(badgeData);
                }
            }
        }
    }

}
