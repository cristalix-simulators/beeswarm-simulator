package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerRightClickNpcQuestEventListener
        implements BukkitEventListener<PlayerRightClickNpcEvent> {

    @Override
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata("quest-npc")) return;

        var questKey = npc.getString("quest-npc");
        var provider = npc.getString("quest-provider");
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var quest = gamePlayer.getQuests().getCurrentQuest(questKey);

//        if (quest == null)
//            questService.startQuest(user, bear, getQuest(bear, 0));
//        else if (quest.getState() == QuestState.FINISHED)
//            questService.startQuest(user, bear, getQuest(bear, quest.getName()));
//        else if (quest.getState() == QuestState.COMPLETED)
//            questService.endQuest(user, bear, quest);
//        else
//            questService.showDuring(player, quest);
    }

}
