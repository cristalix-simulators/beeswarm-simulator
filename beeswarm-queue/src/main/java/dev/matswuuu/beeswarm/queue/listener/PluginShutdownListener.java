package dev.matswuuu.beeswarm.queue.listener;

import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.library.configuration.ContextPreShutdownEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PluginShutdownListener implements ApplicationListener<ContextPreShutdownEvent> {

    @Override
    public void onApplicationEvent(@NotNull ContextPreShutdownEvent event) {
        try {
            var directory = Bukkit.getWorld(Constants.DEFAULT_WORLD_NAME).getWorldFolder();
            FileUtils.deleteDirectory(directory);
        } catch (Exception e) {
            log.error("error deleting world", e);
        }
    }

}
