package dev.matswuuu.beeswarm.badge.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import ru.cristalix.core.i18n.I18n;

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
