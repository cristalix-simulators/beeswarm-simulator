package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

public record Badge(String name,
                    String localizedName,
                    String imagePath,
                    QuestRequirement requirement,
                    String requirementValue,
                    List<Double> requirementValues,
                    Stats buff,
                    List<Float> buffValues) {

}
