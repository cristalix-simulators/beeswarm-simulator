package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.handler.BoosterHandler;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import ru.cristalix.wada.Wada;

import java.util.Collection;
import java.util.UUID;

public abstract class StatBoosterHandler implements BoosterHandler {

    private void changeStats(Player player, Booster booster, int multiplier) {
        var user = GamePlayerUtil.getGamePlayer(player);
        var percent = booster.getValue();
        StatUtil.merge(user, booster.getBuff(), percent * multiplier);
    }

    @Override
    public void applyBooster(Collection<Player> players, Booster booster) {
        for (var playerId : players) {
            changeStats(playerId, booster, 1);
        }
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        for (var playerId : players) {
            changeStats(playerId, booster, -1);
        }
    }

}