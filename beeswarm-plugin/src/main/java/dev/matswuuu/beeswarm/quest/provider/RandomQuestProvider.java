package dev.matswuuu.beeswarm.quest.provider;

import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.configuration.RandomQuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import org.springframework.stereotype.Component;

@Component
public class RandomQuestProvider implements QuestProvider<RandomQuestGiver> {

    @Override
    public Class<? extends QuestGiver> getHandleClass() {
        return RandomQuestGiver.class;
    }

    @Override
    public QuestData getQuestData(User gamePlayer, RandomQuestGiver questGiver) {
        var questKey = questGiver.getQuestKey();
        var questProperties = RandomUtil.getRandomElement(questGiver.getQuests());
        return new QuestData(questKey, questProperties.reward(), questProperties.requirements());
    }

}
