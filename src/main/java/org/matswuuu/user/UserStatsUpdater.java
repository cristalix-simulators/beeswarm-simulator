package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Statistic;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.Map;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class UserStatsUpdater extends BukkitRunnable {

    UserDataService userDataService;
    UserService userService;

    private void addPotion(User user, Stats buff, PotionEffectType type) {
        val player = user.getPlayer();
        player.removePotionEffect(type);

        var value = user.getStats().get(buff).intValue();
        if (value == 0) return;
        value = Math.max(value / 3, 1);

        val potion = new PotionEffect(type, 1_000_000, value, false, false);
        player.addPotionEffect(potion);
    }

    private void updatePlayTime(User user) {
        user.setSecondsPlayed(user.getSecondsPlayed() + 1);

        val player = user.getPlayer();
        val ticksPlayed = player.getStatistic(Statistic.PLAY_ONE_TICK);
        if (ticksPlayed / 20 / 60 / 60 >= 1) {
            player.setStatistic(Statistic.PLAY_ONE_TICK, 0);
            userService.complete(user, QuestRequirement.PLAYTIME, Map.of("VALUE", 1L));
        }
    }

    @Override
    public void run() {
        for (val user : userDataService.getOnlineUsers()) {
            addPotion(user, Stats.MOVE_SPEED, PotionEffectType.SPEED);
            addPotion(user, Stats.JUMP_POWER, PotionEffectType.JUMP);

            updatePlayTime(user);

            val honey = user.getHoney();
            val pollen = user.getPollen();
            val capacity = user.getCapacity();

            new AdvancedModTransfer()
                    .writeDouble(honey)
                    .writeDouble(pollen)
                    .writeDouble(capacity)
                    .send("bss:update_overlay", user);
        }
    }

}
