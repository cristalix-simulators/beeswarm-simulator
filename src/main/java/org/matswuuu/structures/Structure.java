package org.matswuuu.structures;

import lombok.*;
import lombok.experimental.FieldDefaults;
import me.func.mod.Anime;
import me.func.mod.util.Utils;
import net.cristalix.paper.CristalixProtocol;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.A;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TransferQueue;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {
    double x1;
    double y1;
    double z1;

    double x2;
    double y2;
    double z2;

    String channel;
    long cooldown;

    protected Structure(int[] loc, String channel, long cooldown) {
        this.x1 = loc[0];
        this.y1 = loc[1];
        this.z1 = loc[2];

        x2 = x1 + 1;
        y2 = y1 + 3;
        z2 = z1 + 1;

        this.channel = channel;
        this.cooldown = cooldown;

        ModTransfer.registerChannel(channel, (p, data) -> speed(p));
    }
}
