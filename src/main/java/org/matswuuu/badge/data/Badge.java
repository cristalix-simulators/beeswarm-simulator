package org.matswuuu.badge.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.data.Stats;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Badge {

    String name;
    String localizedName;
    BadgeType type;
    QuestRequirement requirement;
    String requirementValue;
    long required;
    List<Long> requirementValues;
    Stats buff;
    List<Double> buffValues;

}
