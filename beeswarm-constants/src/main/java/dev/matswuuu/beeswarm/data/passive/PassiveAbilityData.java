package dev.matswuuu.beeswarm.data.passive;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PassiveAbilityData {

    int count;

    long cooldownStart;
    long cooldownEnd;

}
