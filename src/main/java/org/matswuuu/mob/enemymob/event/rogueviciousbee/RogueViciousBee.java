package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.mob.enemymob.event.EventMob;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RogueViciousBee extends EventMob {

    public RogueViciousBee(int health, Field field) {
        super("vicious_bee", "шипастая пчела", "", health,
                15, 8, 0.015, 2, 2, 500, field);
    }

}
