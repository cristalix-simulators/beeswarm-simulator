package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HiveManager implements Listener {
    BeeManager beeManager;

    @Inject
    public HiveManager(BeeManager beeManager) {
        this.beeManager = beeManager;

        ModTransfer.registerChannel("bss:enter_place", (p, data) -> startConversion(p));
        ModTransfer.registerChannel("bss:leave_place", (p, data) -> stopConversion(p));
        ModTransfer.registerChannel("bss:produce", this::finishConversion);
    }

    private void startConversion(Player player) {
        User user = player.getBungeePlayer();

        if (user.getPollen() <= 0) {
            Anime.killboardMessage(player, "§cНет пыльцы.");
            return;
        }

        user.setConverting(true);
        new ModTransfer()
                .writeBoolean(true)
                .send("bss:convert", player);
    }

    private void stopConversion(Player player) {
        User user = player.getBungeePlayer();
        if (!user.isConverting()) return;

        Anime.killboardMessage(player, "§cКонвертация прекращена.");

        user.setConverting(false);
        new ModTransfer()
                .writeBoolean(false)
                .send("bss:convert", player);
    }

    public void finishConversion(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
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
        } else
            user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        new ModTransfer()
                .writeDouble(-10.5)
                .writeDouble(101)
                .writeDouble(18.5)
                .writeDouble(15)
                .writeDouble(2.5)
                .writeInt(0)
                .writeInt(255)
                .writeInt(0)
                .send("bss:create_place", player);
    }
}
