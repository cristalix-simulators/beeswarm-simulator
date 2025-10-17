package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Reward extends AbstractReward {

    RewardType type;
    double min = 1;
    double max = 1;

    @Override
    public String getLocalizedName() {
        switch (type) {
            case ITEM:
            case AMULET:
                return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
            case STAT:
                return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name);
            case LEADERBOARD_DATA:
                return String.format(I18NPattern.DATA_NAME, name);
            default:
                throw new IllegalArgumentException(String.format("Unknown reward type %s", type));
        }
    }

    public double randomizeAmount() {
        return min == max ? min :
                min + (max - min) * new Random().nextDouble();
    }

}
