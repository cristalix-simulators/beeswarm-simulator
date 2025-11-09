package dev.matswuuu.beeswarm.bee.ability.listener.ice;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.field.flower.data.IceStateData;
import dev.matswuuu.beeswarm.field.flower.state.FlowerIceStateService;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.hive.bee.ability.ice.IceBlastAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.water.WaterAbility;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import gg.cristalix.wada.Wada;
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
public class PlayerCollectIceBlastTokenListener {

    FieldService fieldService;
    PollenManager pollenManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<IceBlastAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var field = gamePlayer.getCurrentField();
        if (field == null) return;

        var mid = event.getFlowerBlock().getLocation();
        var token = event.getToken();
        var radius = token.getRadius();
        var levelMultiplier = token.getLevelMultiplier();

        var value = token.getPollenAmount() * gamePlayer.getBees().getAverageLevel();
        var blocks = BlockUtils.getVolume(mid, radius);
        for (var location : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(location);
            if (flowerBlock == null) continue;

            var state = flowerBlock.<IceStateData>getState(FlowerStateKey.ICE);
            if (state == null) continue;
            state.setRemoveTime(0);

            var level = state.getLevel() + 1;
            var pollenMultiplier = level * levelMultiplier;
            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.BEE_POLLEN),
                    Set.of(pollenMultiplier, gamePlayer.getSubscriptions().containsKey(Perk.DOUBLE_POLLEN) ? 2D : 1D),
                    value
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected);
        }
    }

}
