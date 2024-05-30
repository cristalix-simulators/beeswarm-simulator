package org.matswuuu.user.badge;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.bear.quest.AbstractQuest;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.annotations.JsonCache;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends AbstractQuest {

    BadgeType type;
    double[] requirementValues;
    Stats buff;
    double[] buffValues;

    public Badge(String name, String localizedName,
                 Map<Quest.Requirement, Map<String, Double>> allRequirements,
                 BadgeType type, double[] requirementValues, Stats buff,
                 double[] buffValues, double completed) {
        super(name, localizedName, allRequirements);
        this.type = type;
        this.requirementValues = requirementValues;
        this.buff = buff;
        this.buffValues = buffValues;

        val entry = allCompleted.values().stream().toList().getFirst()
                .entrySet().stream().toList().getFirst();
        entry.setValue(completed);
    }

    public double getCompleted() {
        return allCompleted.values().stream().toList()
                .getFirst().values().stream().toList().getFirst();
    }

}
