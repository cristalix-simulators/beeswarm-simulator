package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Statistic;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

@Scheduler(period = 30)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserStatsUpdater implements Runnable {

    GamePlayerService gamePlayerService;
    UserService userService;

    private void addPotion(User user, Stats buff, PotionEffectType type) {
        var player = user.getPlayer();
        if (player == null) return;

        player.removePotionEffect(type);

        var value = user.getStats().get(buff).intValue();
        if (value == 0) return;
        value = Math.max(value / 3, 1);

        var potion = new PotionEffect(type, 1_000_000, value, false, false);
        player.addPotionEffect(potion);
    }

    private void updatePlayTime(User user) {
        var player = user.getPlayer();
        if (player == null) return;

        user.setSecondsPlayed(user.getSecondsPlayed() + 1);

        var ticksPlayed = player.getStatistic(Statistic.PLAY_ONE_TICK);
        if (ticksPlayed / 20 / 60 / 60 >= 1) {
            player.setStatistic(Statistic.PLAY_ONE_TICK, 0);
            userService.complete(user, QuestRequirement.PLAYTIME, Map.of("VALUE", 1L));
        }
    }

    @Override
    public void run() {
        Collection<User> users = gamePlayerService.getOnlineGamePlayers();
        for (var user : users) {
            addPotion(user, Stats.MOVE_SPEED, PotionEffectType.SPEED);
            addPotion(user, Stats.JUMP_POWER, PotionEffectType.JUMP);

            updatePlayTime(user);
            ModTransferManager.get().send("bss:update_overlay", user,
                    user.getHoney(), user.getPollen(), user.getCapacity()
            );
        }
    }

}
