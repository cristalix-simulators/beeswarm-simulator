package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveManager implements InitializableManager {

    BeeManager beeManager;

    @Override
    public void initialize() {
        val loc = new Location(Bukkit.getWorld("start"), -10.5, 101, 18.5);
        val zoneManager = Wada.get().getZoneManager();
        val zone = zoneManager.zoneBuilder()
                .size(5)
                .color(new Color("#e29eff"))
                .location(loc)
                .onCollisionStateChange((p, state) -> {
                    User user = p.getBungeePlayer();

                    if (state) userEntersZone(user);
                    else userLeavesZone(user);
                })
                .build();
        zoneManager.addZone(zone);

        val texture = Utils.getTexturedItemStack("default_hive_slot");
        val world = Bukkit.getWorld("gate_25");
        val entityLoc = new Location(world, 0, 101, -3).toCenterLocation();
        val entity = (ArmorStand) world.spawnEntity(entityLoc, EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        UserModTransfer.registerUserChannel("bss:produce", this::finishConversion);
    }

    private void userEntersZone(User user) {
        if (user.getPollen() <= 0) {
            Utils.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return;
        }

        user.setConverting(true);
        new UserModTransfer()
                .writeBoolean(true)
                .send("bss:convert", user);
    }

    private void userLeavesZone(User user) {
        Utils.sendMessage(user, "beeswarm.hive.stopconvert");

        user.setConverting(false);
        new UserModTransfer()
                .writeBoolean(false)
                .send("bss:convert", user);
    }

    public void finishConversion(User user, UserModTransfer data) {
        val index = data.readInt();
        val bee = beeManager.getBee(user, index);

        if (user.getPollen() == 0) {
            user.setConverting(false);
            new UserModTransfer()
                    .writeBoolean(false)
                    .send("bss:convert", user);
        }

        val stats = user.getStats();
        var honey = (long) (bee.getProductionAmount() * stats.get(Stats.CONVERT_RATE) *
                stats.get(Stats.HONEY_PER_POLLEN));

        val pollen = user.getPollen() - honey;
        if (pollen < 1) {
            honey += (long) pollen;
            user.setPollen(0);
        } else
            user.setPollen(pollen);

        user.setHoney(user.getHoney() + honey);
    }

}
