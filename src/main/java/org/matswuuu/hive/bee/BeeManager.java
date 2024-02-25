package org.matswuuu.hive.bee;

import lombok.val;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.PlayerConsumer;
import org.matswuuu.field.Field;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.UUID;
import java.util.function.Consumer;

public class BeeManager {
    @PlayerConsumer
    public static final Consumer<Player> playerConsumer = player -> {
        val type = player.getLocation().subtract(0, 1, 0).getBlock().getType();
        val user = User.getUser(player);

        user.setOnPollen((type == Material.GRASS) || (type == Material.WOOL));
    };

    public static void collectToken(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val bee = Bee.getBee(user, data.readUUID());
        bee.collectToken(user, data);
    }


    public static void gather(Player player, ModTransfer data) {
        val user = User.getUser(player);
        val bee = Bee.getBee(user, data.readUUID());

        val bLoc = new Location(
                player.getWorld(),
                data.readDouble(),
                data.readDouble(),
                data.readDouble()
        );

        val fb = Field.getBlock(bLoc.getBlock());

        bee.gather(fb);
    }
}
