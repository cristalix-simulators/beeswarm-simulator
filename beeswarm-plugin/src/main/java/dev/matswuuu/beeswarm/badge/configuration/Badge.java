package dev.matswuuu.beeswarm.badge.configuration;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;

import java.util.List;

public record Badge(String name,
                    String imagePath,
                    QuestRequirement requirement,
                    String requirementValue,
                    List<Double> requirementValues,
                    String buff,
                    List<Float> buffValues) {

    public String localizedName() {
        return I18NPattern.BADGE_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
