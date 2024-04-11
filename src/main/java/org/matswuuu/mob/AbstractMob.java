package org.matswuuu.mob;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@AllArgsConstructor
public abstract class AbstractMob {
    UUID uuid = UUID.randomUUID();
    String name;
    String localizedName;
    String description;
    int despawnRadius;
    double speed;
    float width;
    float height;

    @Getter
    @RequiredArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum MobType {
        FRIEND(true),
        FIELD(false),
        BOSS(false),
        EVENT(true),
        ANT(false),
        OTHER(false);

        boolean forEveryone;
    }
}
