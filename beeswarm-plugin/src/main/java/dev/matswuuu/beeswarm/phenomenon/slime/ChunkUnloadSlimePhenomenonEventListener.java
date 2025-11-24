package dev.matswuuu.beeswarm.phenomenon.slime;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChunkUnloadSlimePhenomenonEventListener
        implements BukkitEventListener<ChunkUnloadEvent> {

    GooSlimePhenomenonHandler slimeHandler;

    @Override
    public void onEvent(ChunkUnloadEvent event) {
        slimeHandler.unloadSlimes(event.getChunk());
    }

}
