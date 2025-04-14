package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.StatBooster;
import dev.matswuuu.beeswarm.booster.handler.BoosterHandler;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.Wada;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public abstract class StatBoosterHandler implements BoosterHandler<StatBooster> {

    Wada wada;

    private void changeStats(UUID playerId, StatBooster booster, int multiplier) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
        var percent = booster.getValue();
        StatUtil.merge(user, booster.getBuff(), percent * multiplier);
    }


    @Override
    public void applyBooster(Collection<UUID> playerIds, StatBooster booster) {
        for (var playerId : playerIds) {
            changeStats(playerId, booster, 1);
        }
    }

    @Override
    public void removeBooster(Collection<UUID> playerIds, StatBooster booster) {
        for (var playerId : playerIds) {
            changeStats(playerId, booster, -1);
        }
    }

//    @Override
//    public void removeBooster(UUID playerId, StatBooster booster) {
//        changeStats(playerId, booster, -1);
//    }

}