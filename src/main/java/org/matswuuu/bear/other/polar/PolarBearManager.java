package org.matswuuu.bear.other.polar;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.matswuuu.bear.Bear;
import org.matswuuu.bear.BearService;
import org.matswuuu.quest.BearQuestService;
import org.matswuuu.quest.QuestState;
import org.matswuuu.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PolarBearManager {

    UserService userService;
    BearQuestService bearQuestService;
    BearService bearService;

    @NonFinal
    Bear bear;

    @PostConstruct
    public void init() {
        bearService.addBear(bear, this::npcClick);
    }

    private Quest getQuest() {
        var questsList = bear.getQuests().values().stream().toList();
        var random = new Random();
        var questJson = questsList.get(random.nextInt(questsList.size()));

        return gsonManager.getGson(questJson, Quest.class);
    }

    private void npcClick(Player player) {
        var user = userService.getUser(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if ((quest == null) || (quest.getState() == QuestState.FINISHED))
            bearQuestService.startQuest(user, bear, getQuest());
        else if (quest.getState() == QuestState.COMPLETED)
            bearQuestService.endQuest(user, bear, quest);
        else
            bearQuestService.showDuring(player, quest);
    }

}
