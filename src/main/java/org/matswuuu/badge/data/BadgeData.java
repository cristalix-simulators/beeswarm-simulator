package org.matswuuu.badge.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.quest.data.QuestState;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BadgeData {

    String name;
    BadgeType type;
    QuestRequirement requirement;
    String requirementValue;
    long required;

    @NonFinal
    long completed;
    @NonFinal
    QuestState state;

    public BadgeData(String name, BadgeType type, QuestRequirement requirement,
                     String requirementValue, long required, long completed) {
        this.name = name;
        this.type = type;
        this.requirement = requirement;
        this.requirementValue = requirementValue;
        this.required = required;
        this.completed = completed;
    }

}
