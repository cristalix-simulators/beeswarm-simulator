package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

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
