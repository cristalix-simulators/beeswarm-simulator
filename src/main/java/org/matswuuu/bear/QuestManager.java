package org.matswuuu.bear;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.IDialogModule;

import java.util.ArrayList;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class QuestManager implements InitializableManager {

    IDialogModule dialogModule = Wada.get().getDialogModule();
    ItemManager itemManager;

    @Override
    public void initialize() {
        UserModTransfer.registerUserChannel("bss:request_quests", this::updateQuests);
    }

    private void addQuest(User user, Quest quest) {
        val outData = new UserModTransfer()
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

        outData.send("bss:add_quest", user);
    }

    private void updateQuests(User user, UserModTransfer data) {
        for (val quest : user.getQuests().values()) {
            val outData = new UserModTransfer().writeString(quest.getName());

            for (val e : quest.getCompleted().entrySet()) {
                int i = 0;
                for (val v : e.getValue().values()) {
                    outData.writeInt(i)
                            .writeDouble(v);

                    i++;
                }
            }

            outData.send("bss:update_quest", user);
        }

        new UserModTransfer().send("bss:open_quest_menu", user);
    }

    private void removeQuest(User user, Quest quest) {
        new UserModTransfer()
                .writeString(quest.getName())
                .send("bss:remove_quest", user);
    }

    public void startQuest(User user, Bear bear, int index) {
        val quests = new ArrayList<>(bear.quests().values());
        val quest = GsonUtility.getGson(quests.get(index), Quest.class);

        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getStart())
                .build()
                .send(user.getPlayer());

        val bearName = bear.name();
        user.getQuests().put(bearName, quest);

        addQuest(user, quest);
    }

    public void endQuest(User user, Quest quest) {
        user.changeHoneyAmount(quest.getHoneyReward());
        for (val e : quest.getItemReward().entrySet())
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());

        dialogModule.dialogBuilder()
                .title(quest.getName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build()
                .send(user.getPlayer());

        quest.setState(Quest.State.FINISHED);
        removeQuest(user, quest);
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
