package org.matswuuu.hive.bee.ability.bomb;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.token.UserCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.UserService;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BombManager implements Listener {

    UserService userService;
    FieldService fieldService;
    BeeService beeService;
    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bomb bomb)) return;

        var user = event.getGamePlayer();
        var mid = event.getFlowerBlock().getLocation();
        if (mid == null) return;
        var bombColor = bomb.getColor();

        var radius = (int) (Math.sqrt(bomb.getPollenBlocks()) / 2);
        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();
        var loc1 = new Location(world, x + radius, y, z + radius);
        var loc2 = new Location(world, x - radius, y, z - radius);

        var collected = user.getStats().get(Stats.BOMB_POLLEN) *
                (bomb.getPollenAmount() * beeService.getAverage(user));
        for (var l : Utils.getVolume(loc1, loc2)) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if (fb == null) continue;

            fb.decrease();
            if ((bombColor == Field.FlowerColor.ANY) || (bombColor == fb.getColor()))
                userService.collectPollen(user, fb, collected);
        }

        boostItemManager.execute(user, bomb);
    }

}
