package dev.matswuuu.beeswarm.bee.ability.listener.bomb;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.bomb.Bomb;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.BlockUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectBombTokenListener {

    PollenManager pollenManager;
    FieldService fieldService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Bomb> event) {
        var mid = event.getFlowerBlock().getLocation();
        if (mid == null) return;

        var gamePlayer = event.getGamePlayer();
        var token = event.getToken();
        var bombColor = token.getColor();
        var radius = (int) Math.sqrt(token.getPollenBlocks()) / 2;
        var value = token.getPollenAmount() * gamePlayer.getBees().getAverageLevel();
        var blocks = BlockUtils.getVolume(mid, radius);

        for (var location : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(location);
            if (flowerBlock == null) continue;
            if (bombColor != Field.FlowerColor.ANY && bombColor != flowerBlock.getColor()) continue;

            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.BEE_POLLEN, StatName.BOMB_POLLEN),
                    Set.of(gamePlayer.getSubscriptions().containsKey(Perk.DOUBLE_POLLEN) ? 2D : 1D),
                    value
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected,
                    List.of(StatName.INSTANT_BOMB_CONVERSION));
        }

        new EffectStartEvent<>(gamePlayer, token).callEvent();

        ModTransferManager.get().send(MessageChannel.HIVE_BEE_ABILITY_ACTIVATE, gamePlayer,
                token.getName(), mid.getX(), mid.getY(), mid.getZ());
    }

}
