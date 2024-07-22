package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.badge.data.BadgeType;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BadgeService implements MessageListener {

    UserRepository userRepository;
    UserDataService userDataService;
    Map<String, Badge> badges;

    public Badge getBadge(String name) {
        return badges.get(name);
    }

    private void updateBadgeState(BadgeData badgeData) {
        var badge = badges.get(badgeData.getName());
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
            var badge = badges.get(badgeData.getName());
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
