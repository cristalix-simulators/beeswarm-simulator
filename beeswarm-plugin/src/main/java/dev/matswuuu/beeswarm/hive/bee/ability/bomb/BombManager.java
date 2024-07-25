package dev.matswuuu.beeswarm.hive.bee.ability.bomb;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.PlayerUseBoostItemListener;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BombManager implements Listener {

    UserService userService;
    FieldService fieldService;
    BeeService beeService;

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

        new UserEffectStartEvent(user, bomb).callEvent();
    }

}
