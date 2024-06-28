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
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.guide.GuideService;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.User;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

import java.util.Random;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveManager implements InitializableManager {

    UserRepository userRepository;
    BeeSwarmWorldService beeSwarmWorldService;
    GuideService guideService;

    @Override
    public void initialize() {
//        val pair = beeSwarmWorldService.getPointAndWorld("hiveconvert");
//        val startWorld = pair.getFirst().getWorld();
//        val point = pair.getSecond();
//        val v3 = point.getV3();
//
//        val zone = QuadZone.builder()
//                .size(Integer.parseInt(point.getTag()))
//                .color(new Color("#e29eff"))
//                .location(new Location(startWorld, v3.getX(), v3.getY(), v3.getZ()).add(0.5, 0, 0.5))
//                .onCollisionStateChange((p, state) -> {
//                    User user = p.getBungeePlayer();
//
//                    if (state) userEnterZone(user);
//                    else userLeaveZone(user);
//                })
//                .build();
//        Wada.get().getZoneManager().addZone(zone);
//
//        val texture = Utils.getTexturedItemStack("default_hive_slot");
//        val gate25World = beeSwarmWorldService.getWorldData("gate_25").getWorld();
//        val entityLoc = new Location(gate25World, 0, 101, -3).toCenterLocation();
//        val entity = (ArmorStand) gate25World.spawnEntity(entityLoc, EntityType.ARMOR_STAND);
//        entity.setVisible(false);
//        entity.setHelmet(texture);
//        entity.setGravity(false);
    }

    private void userEnterZone(User user) {
        if (user.getPollen() == 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return;
        }

        user.setConverting(true);
        new AdvancedModTransfer()
                .writeBoolean(true)
                .send("bss:convert", user);
    }

    private void userLeaveZone(User user) {
        if (user.isConverting())
            MessageUtil.sendMessage(user, "beeswarm.hive.stopconvert");

        user.setConverting(false);
        new AdvancedModTransfer()
                .writeBoolean(false)
                .send("bss:convert", user);
    }

    private void convert(User user, Bee bee) {
        val stats = user.getStats();
        val honey = (long) (bee.getProductionAmount() * stats.get(Stats.CONVERT_RATE)) *
                stats.get(Stats.HONEY_PER_POLLEN) * (bee.isGifted() ? 1.5 : 1);

        val pollen = user.getPollen() - honey;
        user.setHoney(user.getHoney() + honey);

        if (pollen < 1) {
            guideService.sendNextPath(user.getPlayer(), 3);

            user.setConverting(false);
            new AdvancedModTransfer()
                    .writeBoolean(false)
                    .send("bss:convert", user);

            user.setPollen(0);
        } else {
            user.setPollen(pollen);
        }
    }

    @RepeatingTask(period = 20 * 5)
    public class Converter extends BukkitRunnable {

        @Override
        public void run() {
            val random = new Random();
            for (val user : userRepository.getOnlineUsers()) {
                if (!user.isConverting()) continue;

                val hasSubscription = user.getSubscriptions().containsKey("honey_speed");
                for (val b : user.getBees().values())
                    if ((b != null) && (hasSubscription || random.nextInt() < 75)) convert(user, b);
            }
        }

    }

}
