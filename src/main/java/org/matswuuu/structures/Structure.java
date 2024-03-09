package org.matswuuu.structures;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.util.ModTransfer;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {
    UUID key = UUID.randomUUID();
    String channel;
    double x1;
    double y1;
    double z1;

    double x2;
    double y2;
    double z2;

    long cooldown;

    protected Structure(String channel, int[] loc, long cooldown) {
        this.channel = channel;
        this.x1 = loc[0];
        this.y1 = loc[1];
        this.z1 = loc[2];

        x2 = x1 + 1;
        y2 = y1 + 3;
        z2 = z1 + 1;

        this.cooldown = cooldown;
    }
}
