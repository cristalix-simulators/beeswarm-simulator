package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.structure.WorldManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class RogueViciousBeeManager implements Manager {
    
    final WorldManager worldManager;

    String world;
    Collection<SpikeCircle> spikeCircles;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            if (spikeCircles != null) {
                if (event.getTo().equals(world)) spikeCircles.forEach(WorldContext::add);
                else spikeCircles.forEach(WorldContext::remove);
            }
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerContextChannel("bss:load-vicious", this::load);
    }

    private void load(ByteBufHandlerService byteBufHandlerService, AdvancedByteBuf data) {
        this.world = data.readString();
        this.spikeCircles = byteBufHandlerService.readCollection(data, SpikeCircle.class);
        if (worldManager.getWorldName().equals(world))
            spikeCircles.forEach(WorldContext::add);
    }

}
