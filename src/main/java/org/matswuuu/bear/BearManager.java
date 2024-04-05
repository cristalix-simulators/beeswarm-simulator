package org.matswuuu.bear;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.entity.Player;
import org.matswuuu.BeeSwarm;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.IDialogModule;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BearManager {
    IDialogModule dialogModule = Wada.get().getDialogModule();

    Map<String, Bear> bears = new HashMap<>();
    ItemManager itemManger;

    @Inject
    public BearManager(ItemManager itemManager) {
        this.itemManger = itemManager;

        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "bear"), new String[]{"json"}, true);

        for (val file : files) {
            val gson = GsonUtility.getGson(file, Bear.class);
            createNpc(gson);
            bears.put(gson.name(), gson);
        }
    }

    private void createNpc(Bear bear) {
        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(bear.name())
                .location(bear.loc())
                .onPlayerRightClick(p -> npcClick(p, bear))
                .build();
        npcModule.addNpc(npc);
    }

    private void npcClick(Player player, Bear bear) {
        User user = player.getBungeePlayer();
        val quest = user.getQuests().get(bear.name());

        val questsNames = new ArrayList<>(bear.quests().keySet());

        if (quest == null)
            startQuest(player, bear, 0);
        else if (quest.getState() == Quest.State.FINISHED)
            startQuest(player, bear, questsNames.indexOf(quest.getName()) + 1);
        else if (quest.getState() == Quest.State.COMPLETED)
            endQuest(player, quest);
        else
            showDuring(player, quest);
    }

    private void startQuest(Player player, Bear bear, int index) {
        User user = player.getBungeePlayer();
        val quests = new ArrayList<>(bear.quests().values());
        val quest = GsonUtility.getGson(quests.get(index), Quest.class);

        val dialog = dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getStart())
                .build();
        dialog.send(player);

        user.getQuests().put(bear.name(), quest);
    }

    private void endQuest(Player player, Quest quest) {
        User user = player.getBungeePlayer();

        user.changeHoneyAmount(quest.getHoneyReward());
        for (val e : quest.getItemReward().entrySet())
            user.changeItemAmount(itemManger.getItem(e.getKey()), e.getValue());

        val dialog = dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build();
        dialog.send(player);

        quest.setState(Quest.State.FINISHED);
    }

    private void showDuring(Player player, Quest quest) {
        val dialog = dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build();
        dialog.send(player);
    }
}
