package org.matswuuu.mob.enemymob.areamob.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.token.PublicToken;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Spike extends PublicToken {

    Field field;

    public Spike(Field field, Location location) {
        super("small_spike", 10, TimeUnit.MINUTES);
        this.field = field;

        create(location);
    }

}
