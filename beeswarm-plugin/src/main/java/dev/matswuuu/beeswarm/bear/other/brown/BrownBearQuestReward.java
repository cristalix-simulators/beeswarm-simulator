package dev.matswuuu.beeswarm.bear.other.brown;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BrownBearQuestReward {

    int questNumber;
    String item;
    long amount;

}
