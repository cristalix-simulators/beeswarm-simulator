package dev.matswuuu.beeswarm.bear.other.polar;

import dev.matswuuu.beeswarm.bear.Bear;
import dev.matswuuu.beeswarm.bear.BearManager;
import dev.matswuuu.beeswarm.quest.BearQuestManager;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.UserUtil;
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

    BearQuestManager bearQuestManager;
    BearManager bearManager;

    @NonFinal
    Bear bear;

    @PostConstruct
    public void init() {
        bearManager.addBear(bear, this::npcClick);
    }

    private BearQuestData getQuest() {
        var questsList = bear.getQuests();
        var random = new Random();
        var bearQuest = questsList.get(random.nextInt(questsList.size()));

        return new BearQuestData(bearQuest);
    }

    private void npcClick(Player player) {
        var user = UserUtil.getUser(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if ((quest == null) || (quest.getState() == QuestState.FINISHED))
            bearQuestManager.startQuest(user, bear, getQuest());
        else if (quest.getState() == QuestState.COMPLETED)
            bearQuestManager.endQuest(user, bear, quest);
        else
            bearQuestManager.showDuring(player, quest);
    }

}
