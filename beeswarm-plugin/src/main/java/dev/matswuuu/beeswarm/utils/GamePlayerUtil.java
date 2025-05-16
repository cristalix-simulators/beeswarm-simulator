package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.stat.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@UtilityClass
public class GamePlayerUtil {

    public User getGamePlayer(Player player) {
        return player == null ? null : player.getBungeePlayer();
    }

    public User getGamePlayer(UUID uuid) {
        return getGamePlayer(Bukkit.getPlayer(uuid));
    }

    public User getGamePlayer(String playerName) {
        return getGamePlayer(Bukkit.getPlayer(playerName));
    }

    public void playSound(User user, Sound sound) {
        var player = user.getPlayer();
        player.playSound(player.getLocation(), sound, 1, 1);
    }

    public long getRespawnTime(User gamePlayer, EnemyMob mob) {
        var respawnTime = gamePlayer.getStatMap().getValue(StatName.MOB_RESPAWN_TIME);
        if (gamePlayer.getSubscriptions().containsKey("fast-mob-respawn-perk")) {
            respawnTime += 0.15F;
        }

        return (long) (mob.getRespawnCooldown() * (1 - respawnTime));
    }

}
