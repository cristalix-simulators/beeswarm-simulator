package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.payload.QuestMenuOpenPayload;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestMenu {

    MessageService messageService;

    public void open(Player player) {
        var payload = new QuestMenuOpenPayload();
        messageService.send(player, MessageChannel.QUEST_MENU_OPEN, payload);
    }

}
