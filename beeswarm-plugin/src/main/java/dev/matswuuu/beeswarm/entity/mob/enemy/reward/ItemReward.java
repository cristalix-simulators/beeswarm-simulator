package dev.matswuuu.beeswarm.entity.mob.enemy.reward;

import dev.matswuuu.beeswarm.utils.probability.Probable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class ItemReward implements Probable {

    String itemName;
    int min;
    int max;
    double probability;

}