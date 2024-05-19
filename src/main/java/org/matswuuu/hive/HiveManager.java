package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveManager implements InitializableManager {

    WorldManager worldManager;
    BeeManager beeManager;

    @Override
    public void initialize() {
        val pair = worldManager.getPointAndWorld("hive");
        val startWorld = pair.getFirst().getWorld();
        val point = pair.getSecond();
        val v3 = point.getV3();

        val zone = QuadZone.builder()
                .size(Integer.parseInt(point.getTag()))
                .color(new Color("#e29eff"))
                .location(new Location(startWorld, v3.getX(), v3.getY(), v3.getZ()).add(0.5, 0, 0.5))
                .onCollisionStateChange((p, state) -> {
                    User user = p.getBungeePlayer();

                    if (state) userEntersZone(user);
                    else userLeavesZone(user);
                })
                .build();
        Wada.get().getZoneManager().addZone(zone);

        val texture = Utils.getTexturedItemStack("default_hive_slot");
        val gate25World = worldManager.getWorldData("gate_25").getWorld();
        val entityLoc = new Location(gate25World, 0, 101, -3).toCenterLocation();
        val entity = (ArmorStand) gate25World.spawnEntity(entityLoc, EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        AdvancedModTransfer.registerUserChannel("bss:produce", this::finishConversion);
    }

    private void userEntersZone(User user) {
        if (user.getPollen() <= 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return;
        }

        user.setConverting(true);
        new AdvancedModTransfer()
                .writeBoolean(true)
                .send("bss:convert", user);
    }

    private void userLeavesZone(User user) {
        MessageUtil.sendMessage(user, "beeswarm.hive.stopconvert");

        user.setConverting(false);
        new AdvancedModTransfer()
                .writeBoolean(false)
                .send("bss:convert", user);
    }

    public void finishConversion(User user, AdvancedModTransfer data) {
        val index = data.readInt();
        val bee = beeManager.getBee(user, index);

        if (user.getPollen() == 0) {
            user.setConverting(false);
            new AdvancedModTransfer()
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
