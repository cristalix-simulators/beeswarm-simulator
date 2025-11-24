package dev.matswuuu.beeswarm.phenomenon.slime;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.world.ChunkLoadEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChunkLoadSlimePhenomenonEventListener
        implements BukkitEventListener<ChunkLoadEvent> {

    GooSlimePhenomenonHandler slimeHandler;

    @Override
    public void onEvent(ChunkLoadEvent event) {
        slimeHandler.loadSlimes(event.getChunk());
    }

}
