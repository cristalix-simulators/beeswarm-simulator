package org.matswuuu.event.player;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

@RepeatingTask(period = 1)
public class PlayerMove extends BukkitRunnable {
    public static final Set<Consumer<Player>> moveConsumers = new HashSet<>();

    @Override
    public void run() {
        for (val p : Bukkit.getOnlinePlayers())
            for (val consumer : moveConsumers)
                consumer.accept(p);
    }

}
