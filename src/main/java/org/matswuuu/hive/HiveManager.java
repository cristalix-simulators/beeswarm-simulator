package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HiveManager implements Listener {
    BeeManager beeManager;

    @Inject
    public HiveManager(WorldsManager worldsManager, BeeManager beeManager) {
        this.beeManager = beeManager;

        val loc = new Location(worldsManager.getWorld("start").getWorld(), -10.5, 101, 18.5);
        val zoneManager = Wada.get().getZoneManager();
        val zone = zoneManager.zoneBuilder()
                .size(5)
                .color(new Color("#e29eff"))
                .location(loc)
                .onCollisionStateChange((p, state) -> {
                    if (state) playerEnterZone(p);
                    else playerLeaveZone(p);
                })
                .build();
        zoneManager.addZone(zone);

        ModTransfer.registerChannel("bss:produce", this::finishConversion);
    }

    private void playerEnterZone(Player player) {
        User user = player.getBungeePlayer();

        if (user.getPollen() <= 0) {
            Anime.killboardMessage(player, "beeswarm.instantconverter.notenoughtpollen");
            return;
        }

        user.setConverting(true);
        new ModTransfer()
                .writeBoolean(true)
                .send("bss:convert", player);
    }

    private void playerLeaveZone(Player player) {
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
        val index = data.readInt();
        val bee = beeManager.getBee(player, index);

        if (user.getPollen() == 0) {
            user.setConverting(false);
            new ModTransfer()
                    .writeBoolean(false)
                    .send("bss:convert", player);
        }

        var honey = bee.produce(player);
        val pollen = user.getPollen() - honey;

        if (pollen < 1) {
            honey += (long) pollen;
            user.setPollen(0);
        } else
            user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }
}
