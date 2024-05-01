package org.matswuuu.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MovementManager {

    List<Consumer<Player>> listeners = new ArrayList<>();

    public void addListener(Consumer<Player> listener) {
        listeners.add(listener);
    }

    public void removeListener(Consumer<Player> listener) {
        listeners.remove(listener);
    }

    @RepeatingTask(period = 1)
    public class MoveListener extends BukkitRunnable {

        @Override
        public void run() {
            for (val player : Bukkit.getOnlinePlayers()) {
                for (val listener : new ArrayList<>(listeners))
                    listener.accept(player);
            }
        }

    }

}
