package dev.matswuuu.beeswarm.stat.calculator;

import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.entity.Player;

import java.util.Map;

public interface PlayerStatCalculator {

    Map<String, Float> calculatePlayerStats(User gamePlayer);

}
