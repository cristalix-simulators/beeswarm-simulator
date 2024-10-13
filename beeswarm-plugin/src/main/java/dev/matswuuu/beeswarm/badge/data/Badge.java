package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Badge {

    String name;
    String localizedName;
    String imagePath;
    QuestRequirement requirement;
    String requirementValue;
    List<Double> requirementValues;
    Stats buff;
    List<Float> buffValues;

}
