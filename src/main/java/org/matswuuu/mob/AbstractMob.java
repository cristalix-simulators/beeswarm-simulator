package org.matswuuu.mob;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public abstract class AbstractMob {
    String name;
    String localizedName;
    String description;

    @Getter
    @RequiredArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum MobType {
        FRIEND(true),
        FIELD(false),
        BOSS(false),
        EVENT(true);

        boolean forEveryone;
    }
}
