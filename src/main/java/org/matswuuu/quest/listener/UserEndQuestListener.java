package org.matswuuu.quest.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.quest.UserEndQuestEvent;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.UserService;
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
