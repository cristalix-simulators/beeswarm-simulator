package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Collection;

@UtilityClass
public class SoundUtil {

    public void playSound(Collection<? extends Player> players, Sound sound) {
        for (var player : players) {
            playSound(player, sound);
        }
    }

    public void playSound(Player player, Sound sound) {
        player.playSound(player.getLocation(), sound, 1, 1);
    }

}
