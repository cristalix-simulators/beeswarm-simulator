package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.mob.enemymob.event.EventMob;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RogueViciousBee extends EventMob {
    boolean gifted;

    public RogueViciousBee(int health, boolean gifted) {
        super("vicious_bee", "шипастая пчела", "", health, 15, 8, 0.015, 2, 2);
        this.gifted = gifted;
    }
}
