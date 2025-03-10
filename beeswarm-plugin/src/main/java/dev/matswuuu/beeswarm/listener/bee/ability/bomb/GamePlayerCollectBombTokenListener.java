package dev.matswuuu.beeswarm.listener.bee.ability.bomb;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.hive.bee.ability.bomb.Bomb;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.PollenUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectBombTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;
    BeeService beeService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Bomb> event) {
        var mid = event.getFlowerBlock().getLocation();
        if (mid == null) return;

        var gamePlayer = event.getGamePlayer();
        var token = event.getToken();
        var bombColor = token.getColor();

        var radius = Math.sqrt(token.getPollenBlocks()) / 2;
        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();
        var loc1 = new Location(world, x + radius, y, z + radius);
        var loc2 = new Location(world, x - radius, y, z - radius);

        var value = token.getPollenAmount() * ObjectUtils.getAverageLevel(gamePlayer.getBees());
        for (var location : Utils.getVolume(loc1, loc2)) {
            var flowerBlock = fieldService.getFlowerBlock(location);
            if (flowerBlock == null) continue;
            if (bombColor != Field.FlowerColor.ANY && bombColor != flowerBlock.getColor()) continue;

            var collected = PollenUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.BEE_POLLEN, StatName.BOMB_POLLEN),
                    Set.of(gamePlayer.getSubscriptions().containsKey("double_pollen") ? 2D : 1D),
                    value
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected);
        }

        new UserEffectStartEvent<>(gamePlayer, token).callEvent();

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE, gamePlayer,
                token.getName(), mid.getX(), mid.getY(), mid.getZ());
    }

}
