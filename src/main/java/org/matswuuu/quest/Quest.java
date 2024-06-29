package org.matswuuu.quest;

import java.util.Map;

public interface Quest {

    String getName();

    QuestState getState();

    void complete(QuestRequirement requirement, Map<String, Long> map);

}
