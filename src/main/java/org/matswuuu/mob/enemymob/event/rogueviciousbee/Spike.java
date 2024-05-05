package org.matswuuu.mob.enemymob.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.token.PublicToken;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Spike extends PublicToken {

    Field field;

    public Spike(Field field, Location location) {
        super("small_spike");
        this.field = field;

        create(location);
    }

}
