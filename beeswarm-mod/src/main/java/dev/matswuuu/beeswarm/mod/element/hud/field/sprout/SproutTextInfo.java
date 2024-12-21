package dev.matswuuu.beeswarm.mod.element.hud.field.sprout;

import dev.matswuuu.beeswarm.mod.element.hud.TextInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SproutTextInfo extends TextInfo {

    String field;
    UUID worldTextId;
    int health;
    long timeRemove;

}
