package dev.matswuuu.beeswarm.mod.entity.mob.enemy.event.rogueviciousbee;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeManager implements Manager {

    Cache<UUID, SpikeCircle> circles = CacheBuilder.newBuilder()
            .expireAfterWrite(4, TimeUnit.SECONDS)
            .removalListener((RemovalListener<UUID, SpikeCircle>) notification ->
                    WorldContext.remove(notification.getValue())
            )
            .build();
    WorldService worldService;

    @NonFinal
    String world;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            val values = circles.asMap().values();
            if (event.getTo().equals(world)) values.forEach(WorldContext::add);
            else values.forEach(WorldContext::remove);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel(
//                ModTransferChannel.SPAWN_ROGUE_VICIOUS_BEE_CIRCLES,
//                this::spawnCircles
//        );
    }

    private void spawnCircles(AdvancedByteBuf data) {
        world = data.readString();

        while (data.isReadable()) {
            val entity = Enginex.getWorld().getEntity(data.readInt());
            if (entity == null) continue;

            val circle = new SpikeCircle(entity);
            if (worldService.getWorldName().equals(world)) WorldContext.add(circle);
            circles.put(entity.getUniqueID(), circle);
        }
    }

}
