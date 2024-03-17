package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.EventListener;
import org.matswuuu.events.PlayerMove;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.function.Consumer;

//@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveManager {
    UserManager userManager;
    WorldsManager worldsManager;
    BeeManager beeManager;

//    @Inject
    public HiveManager(UserManager userManager, WorldsManager worldsManager, BeeManager beeManager) {
        this.userManager = userManager;
        this.worldsManager = worldsManager;
        this.beeManager = beeManager;

        Consumer<Player> playerConsumer = player -> {
            val user = userManager.getUser(player);
            if (!user.isConverting()) return;

            val world = worldsManager.getLocationWorld("start").getWorld();
            val convertLoc = new Location(world, -10, 101, 17);

            if (player.getLocation().distanceSquared(convertLoc) > 9) {
                user.setConverting(false);
                new ModTransfer()
                        .writeBoolean(false)
                        .send("bss:convert", player);

                Anime.killboardMessage(player, "§cКонвертация прекращена.");
            }
        };

        PlayerMove.moveConsumers.add(playerConsumer);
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
//        val user = userManager.getUser(player);
//        val uuid = data.readUUID();
//        val bee = beeManager.getBee(player, uuid);
//
//        if (user.getPollen() == 0) {
//            user.setConverting(false);
//            new ModTransfer()
//                    .writeBoolean(false)
//                    .send("bss:convert", player);
//        }
//
//        var honey = beeManager.produce(player, bee);
//        val pollen = user.getPollen() - honey;
//
//        if (pollen < 1) {
//            honey += (long) pollen;
//            user.setPollen(0);
//        } else user.setPollen(pollen);
//
//        user.setHoney(user.getHoney() + honey);
    }
}
