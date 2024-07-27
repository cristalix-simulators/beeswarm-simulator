package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.badge.BadgeService;
import dev.matswuuu.beeswarm.bear.BearQuest;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.BearQuestService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CompleteTaskListener implements Listener {

    BadgeService badgeService;
    BearQuestService bearQuestService;

    @GenericEventHandler
    public void onUserCompleteTask(UserCompleteTaskEvent event) {
        var user = event.getGamePlayer();
        var requirement = event.getRequirement();
        var map = event.getMap();

        badgeService.completeBadges(user, requirement, map);
        bearQuestService.completeQuests(user, requirement, map);
    }

}
