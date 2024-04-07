package org.matswuuu.bear;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.IDialogModule;
import ru.cristalix.wada.util.ModTransfer;

import java.util.ArrayList;
import java.util.Enumeration;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestManager {
    IDialogModule dialogModule = Wada.get().getDialogModule();
    ItemManager itemManager;

    @Inject
    public QuestManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:request_quests", this::updateQuests);
    }

    private void addQuest(Quest quest, Player player) {
        val outData = new ModTransfer()
                .writeString(quest.getName())
                .writeString(quest.getLocalizedName());

        for (val e : quest.getRequirements().entrySet()) {
            val requirement = e.getKey();
            val completed = quest.getCompleted().get(requirement);
            val template = requirement.getTemplate();

            for (val e1 : e.getValue().entrySet()) {
                val key = e1.getKey();
                val value = e1.getValue();

                val args = key.isEmpty() ? new Object[]{value} : new Object[]{key, value};

                outData.writeString(I18n.of(template, args))
                        .writeDouble(value)
                        .writeDouble(completed.containsKey(key) ? completed.get(key) : 0);
            }
        }

        outData.send("bss:add_quest", player);
    }

    private void updateQuests(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();

        for (val quest : user.getQuests().values()) {
            val outData = new ModTransfer().writeString(quest.getName());

            for (val e : quest.getCompleted().entrySet()) {
                int i = 0;
                for (val v : e.getValue().values()) {
                    outData.writeInt(i)
                            .writeDouble(v);

                    i++;
                }
            }

            outData.send("bss:update_quest", player);
        }

        new ModTransfer().send("bss:open_quest_menu", player);
    }

    private void removeQuest(Player player, Quest quest) {
        new ModTransfer()
                .writeString(quest.getName())
                .send("bss:remove_quest", player);
    }

    public void startQuest(Player player, Bear bear, int index) {
        User user = player.getBungeePlayer();
        val quests = new ArrayList<>(bear.quests().values());
        val quest = GsonUtility.getGson(quests.get(index), Quest.class);

        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getStart())
                .build()
                .send(player);

        val bearName = bear.name();
        user.getQuests().put(bearName, quest);

        addQuest(quest, player);
    }

    public void endQuest(Player player, Quest quest) {
        User user = player.getBungeePlayer();

        user.changeHoneyAmount(quest.getHoneyReward());
        for (val e : quest.getItemReward().entrySet())
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());

        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build()
                .send(player);

        quest.setState(Quest.State.FINISHED);
        removeQuest(player, quest);
    }

    public void showDuring(Player player, Quest quest) {
        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build()
                .send(player);
    }
}
