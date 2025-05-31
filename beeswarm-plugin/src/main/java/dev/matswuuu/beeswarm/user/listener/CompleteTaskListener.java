package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.badge.service.BadgeManager;
import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CompleteTaskListener {

    BadgeManager badgeManager;
    QuestService questService;
    BattlePassService battlePassService;

    @GenericEventHandler
    public void onUserCompleteTask(UserCompleteTaskEvent event) {
        var gamePlayer = event.getGamePlayer();
        var requirement = event.getRequirement();
        var map = event.getMap();

        badgeManager.completeBadges(gamePlayer, requirement, map);
        questService.completeQuests(gamePlayer, requirement, map);
        battlePassService.completeMissions(gamePlayer, requirement, map);
    }

}
