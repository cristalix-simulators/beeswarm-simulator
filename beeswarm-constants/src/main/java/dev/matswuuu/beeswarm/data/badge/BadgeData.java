package dev.matswuuu.beeswarm.data.badge;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class BadgeData {

    String name;
    String imagePath;
    String buff;
    double buffValue;
    long completed;
    long required;
    BadgeRank rank;

    public String getLocalizedName() {
        return String.format(I18NPattern.BADGE_LOCALIZED_NAME_PATTERN, name);
    }

    public String getLocalizedBuff() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, buff.toLowerCase());
    }

    public String getLocalizedRank() {
        return String.format(I18NPattern.BADGE_RANK_TEMPLATE_PATTERN, rank.name().toLowerCase());
    }

}
