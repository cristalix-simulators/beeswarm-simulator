package dev.matswuuu.beeswarm.data.passive;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class SoulAscenderData extends PassiveAbilityData {

    int souls;

}
