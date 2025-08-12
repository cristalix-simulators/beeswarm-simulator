package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcQuestEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    QuestService questService;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("quest-giver")) return;

        var questKey = npc.getString("quest-giver");
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var quest = gamePlayer.getQuests().getCurrentQuest(questKey);

        if (quest == null || quest.getState() == QuestState.FINISHED) {
            questService.startQuest(gamePlayer, questKey);
        } else if (quest.getState() == QuestState.COMPLETED) {
            questService.finishQuest(gamePlayer, questKey);
        } else {
            questService.showQuest(gamePlayer, questKey);
        }
    }

}
