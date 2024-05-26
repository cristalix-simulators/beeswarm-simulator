package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.Manager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;

@RepeatingTask(period = 20)
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class UserStatsUpdateManager extends BukkitRunnable implements Manager {

    private void addPotion(User user, Stats buff, PotionEffectType type) {
        val player = user.getPlayer();
        player.removePotionEffect(type);

        var value = user.getStats().get(buff).intValue();
        if (value == 0) return;
        value = Math.max(value / 3, 1);

        val potion = new PotionEffect(type, 1_000_000, value, false, false);
        player.addPotionEffect(potion);
    }

    @Override
    public void run() {
        for (val player : Bukkit.getOnlinePlayers()) {
            User user = player.getBungeePlayer();

            addPotion(user, Stats.MOVE_SPEED, PotionEffectType.SPEED);
            addPotion(user, Stats.JUMP_POWER, PotionEffectType.JUMP);

            val honey = user.getHoney();
            val pollen = user.getPollen();
            val capacity = user.getCapacity();

            new AdvancedModTransfer()
                    .writeDouble(honey)
                    .writeDouble(pollen)
                    .writeDouble(capacity)
                    .send("bss:update_overlay", player);
        }
    }

}
