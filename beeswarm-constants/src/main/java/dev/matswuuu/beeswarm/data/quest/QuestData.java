package dev.matswuuu.beeswarm.data.quest;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
public class QuestData {

    String key;
    List<Requirement> requirements;

    @Builder
    @Value
    public static class Requirement {

        QuestRequirement requirement;
        String key;
        long required;
        double completed;

        public String getId() {
            return requirement + ":" + key;
        }

    }

}
