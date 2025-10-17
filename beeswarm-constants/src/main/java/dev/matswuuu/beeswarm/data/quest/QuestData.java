package dev.matswuuu.beeswarm.data.quest;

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
        double required;
        double completed;

        public String getId() {
            return requirement + ":" + key;
        }

    }

}
