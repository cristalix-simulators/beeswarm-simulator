package dev.matswuuu.simulator.beeswarm.util;

import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Supplier;

/**
 * The only way this project schedules a repeating Bukkit task.
 *
 * <p>Bukkit permanently cancels a repeating task the first time it throws, without logging a
 * warning and without any other signal. The monolith's bee loop was {@code @Scheduled} on Spring,
 * where a throw is merely logged and the next tick runs as normal. Ported unguarded, a single bad
 * tick would silently stop pollen collection for the remaining life of the server, so every
 * scheduled task is wrapped in {@link #guard(Runnable, String)} first.
 */
@Slf4j
public final class SafeScheduler {

    private SafeScheduler() {
    }

    /**
     * Wraps a task so that a throw is logged rather than propagated. Returns a plain
     * {@link Runnable} and touches no Bukkit type, so the guard is unit-testable without a server.
     *
     * @param name identifies the task in the log; pass something specific enough to find in a
     *             wall of server output
     */
    public static Runnable guard(Runnable task, String name) {
        return () -> {
            try {
                task.run();
            } catch (Throwable throwable) {
                log.error("Scheduled task '{}' threw; continuing", name, throwable);
            }
        };
    }

    /**
     * Schedules {@code task} on the main thread every {@code periodTicks}, guarded.
     *
     * <p>Must be called from the main thread while the server is running, and never from the
     * injected {@code executor} — that is a virtual-thread pool for I/O and database writes only.
     */
    public static BukkitTask scheduleRepeating(Plugin plugin, Runnable task, String name,
                                               long delayTicks, long periodTicks) {
        return Bukkit.getScheduler().runTaskTimer(plugin, guard(task, name), delayTicks, periodTicks);
    }

    /** {@link #scheduleRepeating(Plugin, Runnable, String, long, long)} for a value-returning task. */
    public static BukkitTask scheduleRepeating(Plugin plugin, Supplier<Void> task, String name,
                                               long delayTicks, long periodTicks) {
        return scheduleRepeating(plugin, task::get, name, delayTicks, periodTicks);
    }

}
