package dev.matswuuu.beeswarm.bear.other.polar;

import dev.matswuuu.beeswarm.bear.Bear;
import dev.matswuuu.beeswarm.bear.BearService;
import dev.matswuuu.beeswarm.quest.BearQuestService;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@ConfigurationProperties("bear.polar")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PolarBearManager {

    UserDataService userDataService;
    BearQuestService bearQuestService;
    BearService bearService;

    @NonFinal
    Bear bear;

    @PostConstruct
    public void init() {
        bearService.addBear(bear, this::npcClick);
    }

    private BearQuestData getQuest() {
        var questsList = bear.getQuests();
        var random = new Random();
        var bearQuest = questsList.get(random.nextInt(questsList.size()));

        return new BearQuestData(bearQuest);
    }

    private void npcClick(Player player) {
        var user = userDataService.getUser(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if ((quest == null) || (quest.getState() == QuestState.FINISHED))
            bearQuestService.startQuest(user, bear, getQuest());
        else if (quest.getState() == QuestState.COMPLETED)
            bearQuestService.endQuest(user, bear, quest);
        else
            bearQuestService.showDuring(player, quest);
    }

}
