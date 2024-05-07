package org.matswuuu.bear;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.entity.Player;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.BeeSwarm;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.Wada;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BearManager implements InitializableManager {

    Map<String, Bear> bears = new HashMap<>();
    QuestManager questManager;

    @Override
    public void initialize() {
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
            questManager.startQuest(user, bear, 0);
        else if (quest.getState() == Quest.State.FINISHED)
            questManager.startQuest(user, bear, questsNames.indexOf(quest.getName()) + 1);
        else if (quest.getState() == Quest.State.COMPLETED)
            questManager.endQuest(user, quest);
        else
            questManager.showDuring(player, quest);
    }

}
