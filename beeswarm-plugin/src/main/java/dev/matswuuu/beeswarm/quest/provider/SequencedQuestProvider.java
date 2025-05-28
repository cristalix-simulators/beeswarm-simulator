package dev.matswuuu.beeswarm.quest.provider;

import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.configuration.RandomQuestGiver;
import dev.matswuuu.beeswarm.quest.configuration.SequencedQuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

@Component
public class SequencedQuestProvider implements QuestProvider<RandomQuestGiver> {

    @Override
    public Class<? extends QuestGiver> getHandleClass() {
        return SequencedQuestGiver.class;
    }

    @Override
    public QuestData getQuestData(User gamePlayer, RandomQuestGiver questGiver) {
        var questKey = questGiver.getQuestKey();
        var questIndex = gamePlayer.getQuests().getCompletedQuestsAmount(questKey);
        var questProperties = questGiver.getQuests().get(questIndex);
        return new QuestData(questKey, questProperties.reward(), questProperties.requirements());
    }

}
