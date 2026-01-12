package dev.matswuuu.beeswarm.bee.ability.listener.heartwave;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.heartwave.HeartWaveAbility;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.service.bee.ability.heartwave.HeartWaveService;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectHeartWaveTokenListener {

    HeartWaveService heartWaveService;
    BeeService beeService;
    PollenManager pollenManager;

    @GenericEventHandler
    public void onEvent(UserCollectTokenEvent<HeartWaveAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var bees = gamePlayer.getBees();
        var token = event.getToken();
        var beeLevel = bees.getUniqueBee("love").getLevel();
        var size = token.getSize(beeLevel);
        var bond = token.getBond(beeLevel);
        var patches = gamePlayer.getStatMap().getValue(StatName.PATCHES_COLLECT);

        var mid = event.getFlowerBlock().getLocation();
        var locations = heartWaveService.getLocations(mid, size);

        for (var location : locations) {
            var v3 = new V3(location.getX(), location.getY(), location.getZ());
            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.BEE_POLLEN),
                    Set.of(gamePlayer.hasPerk(Perk.DOUBLE_POLLEN) ? 4D : 1D),
                    patches
            );
            pollenManager.collectPollen(gamePlayer, location, PollenSource.BEE_ABILITY, collected);

            for (var bee : bees) {
                if (bee == null) continue;
                var beePosition = bee.getPosition();
                if (beePosition.squaredDistance(v3) <= 0.1) {
                    var xp = beeService.getFeedXp(gamePlayer, bond);
                    beeService.feedBee(gamePlayer, bee, xp);
                }
            }
        }
    }

}
