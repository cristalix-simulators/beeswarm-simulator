package dev.matswuuu.beeswarm.bee.ability;

import dev.matswuuu.beeswarm.token.Token;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class  Ability extends Token {

    int beeIndex;

    public Ability(String name, UUID uuid,
                   double lifetime, int beeIndex) {
        super(name, uuid, lifetime);
        this.beeIndex = beeIndex;
    }

}
