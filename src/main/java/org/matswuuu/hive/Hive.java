package org.matswuuu.hive;

import lombok.Getter;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.EntityItemFrame;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.matswuuu.bee.Bee;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class Hive {
    @Getter
    public final static HashMap<User, List<EntityItemFrame>> frames = new HashMap<>();

    public static void convert(Player player) {
        User user = User.getUser(player);

        if (user.getPollen() <= 0) {
            Anime.killboardMessage(player, "§cНет пыльцы.");
            return;
        }

        new ModTransfer()
                .writeBoolean(true)
                .send("beeswarm:convert", player);
    }

    public static void finishConvert(Player player, ModTransfer data) {
        User user = User.getUser(player);
        UUID uuid = data.readUUID();

        Bee bee = user.getBees().stream()
                .filter(b -> b.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);

        if (user.getPollen() == 0) {
            new ModTransfer()
                    .writeBoolean(false)
                    .send("beeswarm:convert", player);
        }

        long honey = bee.produce();

        long pollen = user.getPollen() - honey;
        if (pollen < 1) {
            honey += pollen;
            user.setPollen(0);
        }
        else user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }
}
