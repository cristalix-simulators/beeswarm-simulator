package dev.matswuuu.beeswarm.mod.data.entity.bee.ability;

import dev.matswuuu.beeswarm.mod.data.entity.token.Token;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Ability extends Token {

    int beeIndex;

    @Override
    public void tick() {
        if (alive && timeCreated < System.currentTimeMillis() - 10 * 1_000L)
            new EntityDieEvent<>(this).call();
    }

}
