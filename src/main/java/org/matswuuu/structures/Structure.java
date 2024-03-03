package org.matswuuu.structures;

import lombok.*;
import me.func.mod.Anime;
import me.func.mod.util.Utils;
import net.cristalix.paper.CristalixProtocol;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TransferQueue;

@Getter
public abstract class Structure {
    private final double x1;
    private final double y1;
    private final double z1;
    private final String key;
    private final long cooldown;

    private final double x2;
    private final double y2;
    private final double z2;

    protected Structure(int x1, int y1, int z1, String key, long cooldown) {
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.key = key;
        this.cooldown = cooldown;

        x2 = x1 + 1;
        y2 = y1 + 3;
        z2 = z1 + 1;
    }

    protected Structure(int x1, int y1, int z1) {
        this(x1, y1, z1, "", 0);
    }
}
