package org.matswuuu.user.badge;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.quest.QuestRequirement;
import org.matswuuu.user.Stats;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge {

    BadgeType type;
    QuestRequirement requirement;
    long required;
    long[] requirementValues;
    Stats buff;
    double[] buffValues;

    @NonFinal
    long completed;

    public Badge(BadgeType type, QuestRequirement requirement, long required,
                 long[] requirementValues, Stats buff, double[] buffValues) {
        this.type = type;
        this.requirement = requirement;
        this.required = required;
        this.requirementValues = requirementValues;
        this.buff = buff;
        this.buffValues = buffValues;
    }

}
