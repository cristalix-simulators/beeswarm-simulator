package org.matswuuu.hive.bee.abilities.mark;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MarkManager implements Listener {
//    Cache<UUID, IQuadZone> marksCache = CacheBuilder.newBuilder()
//            .expireAfterWrite(7, TimeUnit.SECONDS)
//            .removalListener(e -> {
//                val zone = (QuadZone) e.getValue();
//                val zoneManager = Wada.get().getZoneManager();
//                zoneManager.removeZone(zone);
//            })
//            .build();
//    UserManager userManager;
//    FieldManager fieldManager;
//
//    @EventHandler
//    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
//        val ability = event.getAbility();
//        if (ability.getClass() != Mark.class) return;
//
//        val player = event.getPlayer();
//        val loc = event.getFlowerBlock().getBlock();
//        val mid = fieldManager.getMid(loc);
//
//        val nbt = new NBTTagCompound();
//        nbt.setString("beeswarm", "token"); // todo: set token texture by name
//        val texture = ItemModifier
//                .modifier(new ItemStack(Material.STONE))
//                .nbt(nbt)
//                .get();
//
//        val pUuid = player.getUniqueId();
//
//        IQuadZone zone;
//        if (marksCache.asMap().containsKey(pUuid)) {
//            zone = marksCache.getIfPresent(pUuid);
//            zone.setSize(zone.getSize() + 2);
//        } else {
//            val zoneManager = Wada.get().getZoneManager();
//            zone = zoneManager.zoneBuilder()
//                    .size(5)
//                    .color(new Color(0, 255, 0))
//                    .location(mid.add(0, 1, 0))
//                    .whoCanView(player)
//                    .onCollisionStateChange((p, state) -> {
//                        User user = player.getBungeePlayer();
//                        user.changeStats(Stats.POLLEN, state ? 0.5 : -0.5);
//                    })
//                    .build();
//
//            zoneManager.addZone(zone);
//        }
//
//        marksCache.put(pUuid, zone);
//    }
//
//    @RepeatingTask(period = 20)
//    public class CacheCleanUp extends BukkitRunnable {
//        @Override
//        public void run() {
//            marksCache.cleanUp();
//        }
//    }
}
