package org.matswuuu.hive.bee.abilities.bomb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.abilities.boost.BoostManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.field.FieldManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BombManager implements Listener {

    FieldManager fieldManager;
    BeeManager beeManager;
    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bomb bomb)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val mid = event.getFlowerBlock();
        if (mid == null) return;
        val bombColor = bomb.getColor();

        val radius = (int) (Math.sqrt(bomb.getPollenBlocks()) / 2);
        val x = mid.getX();
        val y = mid.getY();
        val z = mid.getZ();
        val loc1 = new Location(mid.getWorld(), x + radius, y, z + radius);
        val loc2 = new Location(mid.getWorld(), x - radius, y, z - radius);

        for (val l : Utils.getVolume(loc1, loc2)) {
            val fb = fieldManager.getFlowerBlock(l.getBlock());
            if (fb == null) continue;

            fb.decrease();
            if ((bombColor == Field.FlowerColor.ANY) || (bombColor == fb.getColor())) {
                val collected = user.getStats().get(Stats.BOMB_POLLEN) * (fb.getValue()  +
                        (bomb.getPollenAmount() * beeManager.getAverage(player)));

                fieldManager.addPollen(player, fb, collected);
            }
        }

        boostItemManager.execute(user, bomb);
    }
}
