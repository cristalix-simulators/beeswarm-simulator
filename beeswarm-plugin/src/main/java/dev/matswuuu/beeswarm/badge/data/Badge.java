package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stat;

import java.util.List;

public record Badge(String name,
                    String localizedName,
                    String imagePath,
                    QuestRequirement requirement,
                    String requirementValue,
                    List<Double> requirementValues,
                    String buff,
                    List<Float> buffValues) {

}
