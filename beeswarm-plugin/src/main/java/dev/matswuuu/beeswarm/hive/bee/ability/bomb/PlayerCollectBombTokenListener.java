package dev.matswuuu.beeswarm.hive.bee.ability.bomb;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.message.CursorMessageManager;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectBombTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;
    BeeService beeService;
    CursorMessageManager cursorMessageManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Bomb> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var mid = event.getFlowerBlock().getLocation();
        if (mid == null) return;
        var bombColor = token.getColor();

        var radius = (int) (Math.sqrt(token.getPollenBlocks()) / 2);
        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();
        var loc1 = new Location(world, x + radius, y, z + radius);
        var loc2 = new Location(world, x - radius, y, z - radius);

        var collected = user.getStats().get(Stats.BOMB_POLLEN) *
                (token.getPollenAmount() * beeService.getAverage(user));

        var collectedPollen = 0D;
        var collectedHoney = 0D;
        for (var l : Utils.getVolume(loc1, loc2)) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if (fb == null) continue;

            fb.decrease();
            if ((bombColor == Field.FlowerColor.ANY) || (bombColor == fb.getColor())) {
                var honeyAndPollen = pollenManager.collectPollen(user, fb, collected);
                collectedPollen += honeyAndPollen[0];
                collectedHoney += honeyAndPollen[1];
            }
        }

        cursorMessageManager.send(user, collectedPollen, collectedHoney);

        new UserEffectStartEvent<>(user, token).callEvent();

        var location = token.getLocation();
        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, user,
                token.getName(), location.getX(), location.getY(), location.getZ());
    }

}
