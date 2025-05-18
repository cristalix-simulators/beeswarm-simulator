package dev.matswuuu.beeswarm.quest.provider;

import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.user.data.User;

public interface QuestProvider<T extends QuestGiver> {

    Class<? extends QuestGiver> getHandleClass();

    QuestData getQuestData(User gamePlayer, T questGiver);

}
