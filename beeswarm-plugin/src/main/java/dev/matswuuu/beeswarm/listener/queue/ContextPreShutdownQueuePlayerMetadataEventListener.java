package dev.matswuuu.beeswarm.listener.queue;

import com.mojang.authlib.properties.Property;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.restart.event.PreRestartEvent;
import dev.matswuuu.beeswarm.utils.BSSConstants;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.queue.Constants;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ContextPreShutdownQueuePlayerMetadataEventListener
        implements BukkitEventListener<PreRestartEvent> {

    GamePlayerService gamePlayerService;
    GameWorldService gameWorldService;

    @Override
    public void onEvent(PreRestartEvent event) {
        for (var player : gamePlayerService.getOnlinePlayers()) {
            var locationKey = gameWorldService.getUniqueKey(player.getLocation());
            var properties = PlayerUtil.getGameProfile(player).properties;
            properties.put(BSSConstants.LOCATION_KEY,
                    new Property(BSSConstants.LOCATION_KEY, locationKey));
            properties.put(Constants.SUBTITLE_KEY,
                    new Property(Constants.SUBTITLE_KEY, I18N.BEESWARM_QUEUE_RESTARTING_SUBTITLE));

            MinecraftServer.SERVER.postToMainThread(() ->
                    gameWorldService.teleportToSpawn(player, WorldName.START));
        }
    }

}
