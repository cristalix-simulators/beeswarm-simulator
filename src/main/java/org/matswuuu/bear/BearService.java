package org.matswuuu.bear;

import dev.matswuuu.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.bear.quest.QuestService;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;

import java.util.function.Consumer;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearService {

    GameWorldService gameWorldService;
    QuestService questService;

    public void addBear(AbstractBear bear, Consumer<Player> onClick) {
        val npc = createNpc(bear);
        npc.setOnPlayerRightClick(onClick);
    }

    public IFlexibleNPC createNpc(AbstractBear bear) {
        val name = bear.getName();
        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(bear.getLocalizedName())
                .skinFromUrl(Utils.getPngStorageUrl("entity/bear/" + name))
                .location(gameWorldService.getUniquePointLocation(name))
                .build();
        npcModule.addNpc(npc);

        return npc;
    }

    public Quest getQuest(Bear bear, int index) {
        val questsList = bear.getQuests().values().stream().toList();
        val questJson = questsList.get(index);

        if (questJson == null) return questService.getEndQuest();
        return gsonManager.getGson(questJson, Quest.class);
    }

    public Quest getQuest(Bear bear, String name) {
        val questsNames = bear.getQuests().keySet().stream().toList();
        val index = questsNames.indexOf(name);

        return getQuest(bear, index + 1);
    }

    private void npcClick(Player player, Bear bear) {
        User user = player.getBungeePlayer();
        val pair = user.getQuests().get(bear.getName());
        val quest = pair == null ? null : pair.getSecond();

        if (quest == null)
            questService.startQuest(user, bear, getQuest(bear, 0));
        else if (quest.getState() == Quest.State.FINISHED)
            questService.startQuest(user, bear, getQuest(bear, quest.getName()));
        else if (quest.getState() == Quest.State.COMPLETED)
            questService.endQuest(user, bear, quest);
        else
            questService.showDuring(player, quest);
    }

}
