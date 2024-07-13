package org.matswuuu.user;

import com.google.inject.Singleton;
import dev.matswuuu.scheduler.Scheduler;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Statistic;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 30)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserStatsUpdater implements Runnable {

    UserDataService userDataService;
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
        for (var user : userDataService.getOnlineUsers()) {
            addPotion(user, Stats.MOVE_SPEED, PotionEffectType.SPEED);
            addPotion(user, Stats.JUMP_POWER, PotionEffectType.JUMP);

            updatePlayTime(user);

            var honey = user.getHoney();
            var pollen = user.getPollen();
            var capacity = user.getCapacity();

            new AdvancedModTransfer()
                    .writeDouble(honey)
                    .writeDouble(pollen)
                    .writeDouble(capacity)
                    .send("bss:update_overlay", user);
        }
    }

}
