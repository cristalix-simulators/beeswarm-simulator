package dev.matswuuu.beeswarm.booster.handler.stat;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.handler.BoosterHandler;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import org.bukkit.entity.Player;

import java.util.Collection;

public abstract class StatBoosterHandler implements BoosterHandler {

    @Override
    public void applyBooster(Collection<Player> players, Booster booster) {
        var statName = booster.getBuff();
        var multiplier = booster.getValue();
        for (var player : players) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            gamePlayer.getStatMap().get(statName).addMultiplier(multiplier);
        }
    }

    @Override
    public void removeBooster(Collection<Player> players, Booster booster) {
        var statName = booster.getBuff();
        var multiplier = booster.getValue();
        for (var player : players) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            gamePlayer.getStatMap().get(statName).removeMultiplier(multiplier);
        }
    }

}