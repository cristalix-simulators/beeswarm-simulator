package dev.matswuuu.beeswarm.queue.listener;

import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.bootstarter.event.PluginInitializedEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.WorldNBTStorage;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.Set;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PluginInitializedListener implements ApplicationListener<PluginInitializedEvent> {

    private static final Collection<String> IGNORE_FILES = Set.of("uid.dat", "session.dat", "session.lock");

    GameWorldService gameWorldService;

    private void setSpawnPoint(World world) {
        var location = gameWorldService.getUniquePointLocation("spawn");
        location.setWorld(world);
        world.setSpawnLocation(location);
    }

    @Override
    public void onApplicationEvent(@NotNull PluginInitializedEvent event) {
        var source = gameWorldService.getGameWorld(Constants.QUEUE_WORLD_NAME).getWorld();
        var target = Bukkit.getWorld(Constants.DEFAULT_WORLD_NAME);
        copyWorld(source.getWorldFolder(), target.getWorldFolder());
        setSpawnPoint(target);
    }

    private void copyWorld(File source, File target) {
        if (IGNORE_FILES.contains(source.getName())) return;

        if (source.isDirectory()) {
            if (!target.exists()) target.mkdirs();

            var files = source.list();
            assert files != null;
            for (var file : files) {
                var srcFile = new File(source, file);
                var destFile = new File(target, file);
                copyWorld(srcFile, destFile);
            }
        } else {
            try (var in = new FileInputStream(source);
                 var out = new FileOutputStream(target)) {
                var buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0)
                    out.write(buffer, 0, length);
            } catch (IOException e) {
                log.error("Error during copying world", e);
            }
        }
    }

}
