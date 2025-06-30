package dev.matswuuu.beeswarm.bee.ability;

import dev.matswuuu.beeswarm.token.Token;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Ability extends Token {

    int beeIndex;

    public Ability(String name, UUID uuid,
                   double lifetime, V3 pos, int beeIndex) {
        super(name, uuid, lifetime, pos);
        this.beeIndex = beeIndex;
    }

}
