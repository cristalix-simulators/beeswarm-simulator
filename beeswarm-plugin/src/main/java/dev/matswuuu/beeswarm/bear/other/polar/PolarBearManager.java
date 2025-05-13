package dev.matswuuu.beeswarm.bear.other.polar;

import dev.matswuuu.beeswarm.bear.Bear;
import dev.matswuuu.beeswarm.bear.BearManager;
import dev.matswuuu.beeswarm.bear.quest.service.BearQuestManager;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("bear.polar")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PolarBearManager {

    BearQuestManager bearQuestManager;
    BearManager bearManager;

    @NonFinal
    Bear bear;

    @PostConstruct
    public void init() {
        bearManager.addBear(bear, this::npcClick);
    }

    private QuestData getQuest() {
        var questsList = bear.getQuests();
        var bearQuest = RandomUtil.getRandomElement(questsList);
//        return QuestData.fromQuest(bearQuest);
        return null;
    }

    private void npcClick(Player player) {
        var user = GamePlayerUtil.getGamePlayer(player);
        var quest = user.getQuests().getCurrentQuest(bear.getName());

        if ((quest == null) || (quest.getState() == QuestState.FINISHED))
            bearQuestManager.startQuest(user, bear, getQuest());
        else if (quest.getState() == QuestState.COMPLETED)
            bearQuestManager.endQuest(user, bear, quest);
        else
            bearQuestManager.showDuring(player, quest);
    }

}
