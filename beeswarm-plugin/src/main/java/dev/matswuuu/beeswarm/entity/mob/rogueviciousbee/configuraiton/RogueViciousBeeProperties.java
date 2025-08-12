package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.configuraiton;

import dev.matswuuu.beeswarm.reward.configuration.Reward;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeProperties {

    int basicHealth;
    float width;
    float height;
    double speed;
    String modelPath;
    double[] boundingBox;

    double giftedChance;
    double founderRewardPercent;
    List<Reward> reward;
    List<Reward> giftedReward;

}
