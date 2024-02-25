package org.matswuuu.hive;

import lombok.Getter;
import lombok.Setter;
import lombok.val;
import lombok.var;
import me.func.mod.Anime;
import me.func.protocol.world.GlowingPlace;
import net.minecraft.server.v1_12_R1.EntityItemFrame;
import net.minecraft.server.v1_12_R1.PlayerList;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.PlayerConsumer;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.User;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class Hive {
    @Getter
    public static final HashMap<User, List<EntityItemFrame>> frames = new HashMap<>();

    @Setter
    @Getter
    private static GlowingPlace convertPlace;

    @PlayerConsumer
    public static final Consumer<Player> playerConsumer = player -> {
        val user = User.getUser(player);
        if ((convertPlace == null) || !user.isConverting()) return;

        val convertLoc = new Location(
                Worlds.START.getWorld(),
                convertPlace.getX(),
                convertPlace.getY(),
                convertPlace.getZ()
        );

        if (player.getLocation().distanceSquared(convertLoc) > 9) {
            user.setConverting(false);

            new ModTransfer()
                    .writeBoolean(false)
                    .send("beeswarm:convert", player);

            Anime.killboardMessage(player, "§cКонвертация прекращена.");
        }
    };

    public static void convert(Player player) {
        val user = User.getUser(player);
        if (user.isConverting()) return;

        if (user.getPollen() <= 0) {
            Anime.killboardMessage(player, "§cНет пыльцы.");
            return;
        }

        user.setConverting(true);

        new ModTransfer()
                .writeBoolean(true)
                .send("beeswarm:convert", player);
    }

    public static void finishConvert(Player player, ModTransfer data) {
        val user = User.getUser(player);
        val uuid = data.readUUID();

        val bee = Bee.getBee(user, uuid);

        if (user.getPollen() == 0) {
            user.setConverting(false);

            new ModTransfer()
                    .writeBoolean(false)
                    .send("beeswarm:convert", player);
        }

        var honey = bee.produce();
        val pollen = user.getPollen() - honey;

        if (pollen < 1) {
            honey += pollen;
            user.setPollen(0);
        }
        else user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }
}
