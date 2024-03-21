package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility {
    String name;
    String localizedName;
    AbilityType type;
    double duration;

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }
}
