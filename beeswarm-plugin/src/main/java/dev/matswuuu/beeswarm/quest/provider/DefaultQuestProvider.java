package dev.matswuuu.beeswarm.quest.provider;

import dev.matswuuu.beeswarm.quest.configuration.DefaultQuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

@Component
public class DefaultQuestProvider implements QuestProvider<DefaultQuestGiver> {

    @Override
    public String getKey() {
        return "default";
    }

    @Override
    public QuestData getQuestData(User gamePlayer, DefaultQuestGiver questGiver) {
        var questKey = questGiver.getQuestKey();
        var completedQuests = gamePlayer.getQuests().getCompletedQuestsAmount(questKey);
        var questProperties = questGiver.getQuests().get(completedQuests);

        var requirements = questProperties.possibleRequirements();
        requirements.addAll(questGiver.getPossibleRequirements());


        return null;
    }

}
