package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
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
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLiving;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import dev.xdark.clientapi.event.entity.EntitySpawn;
import dev.xdark.clientapi.event.entity.LivingUpdate;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeManager implements Manager {

    Cache<UUID, SpikeCircle> circles = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .removalListener((RemovalListener<UUID, SpikeCircle>) notification -> {
                WorldContext.remove(notification.getValue());
            })
            .build();
    WorldManager worldManager;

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
        modTransferManager.registerChannel("bss:vicious-circles", this::spawnCircles);
    }

    private void spawnCircles(AdvancedByteBuf data) {
        world = data.readString();

        while (data.isReadable()) {
            val entity = Enginex.getWorld().getEntity(data.readInt());
            val circle = new SpikeCircle(entity);

            if (worldManager.getWorldName().equals(world)) WorldContext.add(circle);
            circles.put(entity.getUniqueID(), circle);
        }
    }

}
