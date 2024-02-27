package org.matswuuu.structures;

import lombok.*;
import me.func.mod.Anime;
import me.func.mod.util.Utils;
import net.cristalix.paper.CristalixProtocol;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TransferQueue;

@Getter
public abstract class Structure {
    private static final Set<Structure> structures = new HashSet<>();

    private final double x1;
    private final double y1;
    private final double z1;
    private final String key;
    private final long cooldown;

    private final double x2;
    private final double y2;
    private final double z2;

    @Setter
    private String world;

    protected Structure(int x1, int y1, int z1, String key, long cooldown) {
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.key = key;
        this.cooldown = cooldown;

        x2 = x1 + 1;
        y2 = y1 + 3;
        z2 = z1 + 1;

        structures.add(this);
    }

    protected Structure(int x1, int y1, int z1) {
        this(x1, y1, z1, "", 0);
    }

    public static void press(Player player, ModTransfer data) {
        val user = User.getUser(player);
        val world = data.readString();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val structure = structures.stream()
                .filter(s -> s.getWorld().equals(world) && (s.getX1() == x) && (s.getY1() == y) && (s.getZ1() == z))
                .findFirst()
                .orElse(null);

        val time = user.getCooldowns().get(structure.getKey());
        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown() * 1_000) {
                Anime.killboardMessage(player, "§cПерезарядка...");
                return;
            }
        }

        structure.press(user);
    }

    public static void loadStructures(Player player) {
        val world = Worlds.getWorld(player.getWorld());

        val outData = new ModTransfer()
                .writeString(world.name());
        world.getStructures().forEach(structure ->
                outData
                        .writeDouble(structure.getX1())
                        .writeDouble(structure.getY1())
                        .writeDouble(structure.getZ1())
                        .writeDouble(structure.getX2())
                        .writeDouble(structure.getY2())
                        .writeDouble(structure.getZ2()));
        outData.send("bss:structures_aabbs", player);
    }

    public void press(User user) {
        user.getCooldowns().put(key, System.currentTimeMillis());
    }
}
