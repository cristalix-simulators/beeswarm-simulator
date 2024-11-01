package dev.matswuuu.beeswarm.mod.data.entity.bee.ability;

import dev.matswuuu.beeswarm.mod.data.entity.token.Token;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Ability extends Token {

    int beeIndex;

}
