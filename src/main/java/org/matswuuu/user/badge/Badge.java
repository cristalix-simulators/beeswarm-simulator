package org.matswuuu.user.badge;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.bear.quest.AbstractQuest;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge {

    BadgeType type;
    Quest.Requirement requirement;
    long required;
    long[] requirementValues;
    Stats buff;
    double[] buffValues;

    @NonFinal
    long completed;

    public Badge(BadgeType type, Quest.Requirement requirement, long required,
                 long[] requirementValues, Stats buff, double[] buffValues) {
        this.type = type;
        this.requirement = requirement;
        this.required = required;
        this.requirementValues = requirementValues;
        this.buff = buff;
        this.buffValues = buffValues;
    }

}
