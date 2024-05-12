package org.matswuuu.structures;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.math.V3;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {

    UUID key = UUID.randomUUID();
    double x1;
    double y1;
    double z1;

    double x2;
    double y2;
    double z2;

    long cooldown;

    protected Structure(V3 loc, long cooldown, TimeUnit timeUnit) {
        this.x1 = loc.getX();
        this.y1 = loc.getY();
        this.z1 = loc.getZ();
        this.cooldown = timeUnit.toMillis(cooldown);

        x2 = x1 + 1;
        y2 = y1 + 3;
        z2 = z1 + 1;
    }

}
