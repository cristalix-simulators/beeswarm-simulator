package org.matswuuu.badge;

import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.matswuuu.badge.data.Badge;
import org.matswuuu.badge.data.BadgeData;
import org.matswuuu.badge.data.BadgeType;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.quest.data.QuestState;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public final class BadgeService implements MessageListener {

    UserRepository userRepository;
    UserDataService userDataService;
    List<Badge> badges;

    public Badge getBadge(String name) {
        return badges.stream()
                .filter(b -> b.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private BadgeData createBadge(String name, BadgeType type, long completed) {
        var badge = getBadge(name);
        var badgeData = new BadgeData(name, type, badge.getRequirement(),
                badge.getRequirementValue(), badge.getRequired(), completed);
        updateBadgeState(badgeData);
        return badgeData;
    }

    public Map<String, BadgeData> createBadges() {
        var map = new HashMap<String, BadgeData>();
        for (var badge : badges) {
            var name = badge.getName();
            map.put(name, createBadge(name, BadgeType.CADET, 0));
        }

        return map;
    }

    private void updateBadgeState(BadgeData badgeData) {
        if (badgeData.getCompleted() >= badgeData.getRequired())
            badgeData.setState(QuestState.COMPLETED);
    }

    private BadgeData nextBadge(BadgeData badgeData) {
        var currentOrdinal = badgeData.getType().ordinal();

        if (currentOrdinal == BadgeType.VALUES.length - 1) {
            badgeData.setState(QuestState.FINISHED);
            return badgeData;
        }

        var nextType = BadgeType.VALUES[currentOrdinal + 1];
        return createBadge(badgeData.getName(), nextType, 0);
    }

    @MessageHandler(channel = "bss:reward_badge")
    private void reward(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var userBadges = user.getBadges();
        var badgeData = userBadges.get(name);
        if (badgeData.getState() != QuestState.COMPLETED) return;

        log.info("{}({}) got reward for {}:{}",
                player.getName(), user.getId(), badgeData.getName(), badgeData.getType());

        var nextBadge = nextBadge(badgeData);
        userBadges.replace(name, nextBadge);

        var type = badgeData.getType();
        var ordinal = type.ordinal();
        var badge = getBadge(name);
        var buff = badge.getBuff();
        var buffValues = badge.getBuffValues();

        if (ordinal > 0) userRepository.changeStats(user, buff, -buffValues.get(ordinal - 1));

        userRepository.changeStats(user, buff, buffValues.get(ordinal));
        userRepository.changeItemAmount(user, "ticket", type.getTickets());
    }

    public void completeBadges(User user, QuestRequirement requirement, Map<String, Long> map) {
        for (var badgeData : user.getBadges().values()) {
            if (badgeData.getRequirement() != requirement) continue;

            for (var e : map.entrySet()) {
                if (e.getKey().equals(badgeData.getRequirementValue())) {
                    badgeData.setCompleted(badgeData.getCompleted() + e.getValue());
                    updateBadgeState(badgeData);
                }
            }
        }
    }

}
