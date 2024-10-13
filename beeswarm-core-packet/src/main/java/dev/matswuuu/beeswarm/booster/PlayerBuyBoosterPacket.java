package dev.matswuuu.beeswarm.booster;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBuyBoosterPacket extends BoosterPacket {

    int amount;
    long duration;

}
