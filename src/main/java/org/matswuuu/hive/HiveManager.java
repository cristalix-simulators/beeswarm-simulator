package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Setter;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import org.matswuuu.structures.Worlds;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.function.Consumer;

@Manager
@Singleton
public class HiveManager {
    private static final Location convertLoc = new Location(Worlds.START.getWorld(), -10, 101, 17);

    private final UserManager userManager;
    private final BeeManager beeManager;

    @Inject
    public HiveManager(UserManager userManager, BeeManager beeManager) {
        this.userManager = userManager;
        this.beeManager = beeManager;

        Consumer<Player> playerConsumer = player -> {
            val user = userManager.getUser(player);
            if (!user.isConverting()) return;

            if (player.getLocation().distanceSquared(convertLoc) > 9) {
                user.setConverting(false);
                new ModTransfer()
                        .writeBoolean(false)
                        .send("bss:convert", player);

                Anime.killboardMessage(player, "§cКонвертация прекращена.");
            }
        };

        PlayerListener.moveConsumers.add(playerConsumer);
    }

    public void convert(Player player) {
        val user = userManager.getUser(player);
        if (user.isConverting()) return;

        if (user.getPollen() <= 0) {
            Anime.killboardMessage(player, "§cНет пыльцы.");
            return;
        }

        user.setConverting(true);
        new ModTransfer()
                .writeBoolean(true)
                .send("bss:convert", player);
    }

    public void finishConvert(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val uuid = data.readUUID();
        val bee = beeManager.getBee(player, uuid);

        if (user.getPollen() == 0) {
            user.setConverting(false);
            new ModTransfer()
                    .writeBoolean(false)
                    .send("bss:convert", player);
        }

        var honey = beeManager.produce(player, bee);
        val pollen = user.getPollen() - honey;

        if (pollen < 1) {
            honey += (long) pollen;
            user.setPollen(0);
        } else user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }
}
