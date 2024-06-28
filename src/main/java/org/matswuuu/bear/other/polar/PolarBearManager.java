package org.matswuuu.bear.other.polar;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.bear.Bear;
import org.matswuuu.bear.BearService;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.bear.quest.QuestService;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;

import java.util.Random;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class PolarBearManager implements InitializableManager {

    GsonManager gsonManager;
    QuestService questService;
    BearService bearService;

    @NonFinal
    Bear bear;

    @Override
    public void initialize() {
        bear = gsonManager.getGson("bear/other/polar.json", Bear.class);
        bearService.addBear(bear, this::npcClick);
    }

    private Quest getQuest() {
        val questsList = bear.getQuests().values().stream().toList();
        val random = new Random();
        val questJson = questsList.get(random.nextInt(questsList.size()));

        return gsonManager.getGson(questJson, Quest.class);
    }

    private void npcClick(Player player) {
        User user = player.getBungeePlayer();
        val pair = user.getQuests().get(bear.getName());
        val quest = pair == null ? null : pair.getSecond();

        if ((quest == null) || (quest.getState() == Quest.State.FINISHED))
            questService.startQuest(user, bear, getQuest());
        else if (quest.getState() == Quest.State.COMPLETED)
            questService.endQuest(user, bear, quest);
        else
            questService.showDuring(player, quest);
    }

}
