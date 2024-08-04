package dev.matswuuu.beeswarm.mob;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class   AbstractMob {

    UUID uuid = UUID.randomUUID();
    String name;
    String localizedName;
    String description;
    double speed;
    float width;
    float height;

}
