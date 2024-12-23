package dev.matswuuu.beeswarm.mod.element.hud.field.sprout;

import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    TextInfo textInfo;
    String field;
    UUID id;
    int health;
    long timeRemove;

}
