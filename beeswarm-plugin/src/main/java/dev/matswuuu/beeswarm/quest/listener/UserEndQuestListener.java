package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserEndQuestListener implements Listener {

    UserService userService;

    @EventHandler
    public void onUserEndQuest(UserEndQuestEvent event) {
        // todo: move to event
        userService.complete(event.getGamePlayer(), QuestRequirement.COMPLETE_QUEST, Map.of("VALUE", 1L));
    }

}
