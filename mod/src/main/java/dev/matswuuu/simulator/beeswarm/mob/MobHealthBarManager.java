package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.Bean;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.event.entity.EntityDataChange;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import dev.xdark.clientapi.event.entity.EntitySpawn;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * Draws a {@link MobHealthBar} over every mob entity in the world: a living entity whose custom NBT
 * carries {@link MobNbt#DISPLAY_NAME}. The server sends nothing else for it; the bars follow the
 * entities' own lifecycle.
 *
 * <ul>
 *     <li>{@link EntitySpawn} adds the bar of a mob entity.</li>
 *     <li>{@link EntityDataChange} updates it as the entity's health or custom NBT changes, and adds
 *     it if the entity has only just become a mob entity. The client applies the metadata of a spawn
 *     packet after the entity joins the world, so this is what adds the bar of a newly spawned
 *     mob.</li>
 *     <li>{@link EntityDespawn} removes it.</li>
 * </ul>
 *
 * <p>A bar whose entity is no longer in the current world, as after a world change that despawns
 * nothing, is removed on the next game loop.
 */
public class MobHealthBarManager implements Bean {

    /**
     * key = entity id
     */
    private final Map<Integer, MobHealthBar> bars = new HashMap<>();

    @Override
    public void init() {
        // The mod may load into a world that already has mobs in it.
        Enginex.getMinecraft().execute(() -> {
            World world = Enginex.getWorld();
            if (world == null) return;

            for (Entity entity : world.getLoadedEntityList()) {
                sync(entity);
            }
        });

        Enginex.registerEvent(EntitySpawn.class, event -> sync(event.getEntity()));
        Enginex.registerEvent(EntityDataChange.class, event -> sync(event.getEntity()));
        Enginex.registerEvent(EntityDespawn.class, event -> remove(event.getEntity().getEntityId()));
        Enginex.registerEvent(GameLoop.class, event -> removeStale());
    }

    @Override
    public void destroy() {
        for (Integer entityId : new ArrayList<>(bars.keySet())) {
            remove(entityId);
        }
    }

    /**
     * Adds, updates or removes the bar of the entity to match whether it is a mob entity now.
     */
    private void sync(Entity entity) {
        if (!isMob(entity)) {
            remove(entity.getEntityId());
            return;
        }

        MobHealthBar bar = bars.get(entity.getEntityId());
        if (bar != null && bar.getEntity().equals(entity)) {
            bar.update();
            return;
        }

        // An entity id the client reuses for a new entity replaces the bar of the old one.
        remove(entity.getEntityId());
        bar = new MobHealthBar((EntityLivingBase) entity);
        bars.put(entity.getEntityId(), bar);
        WorldContext.add(bar);
    }

    private void remove(int entityId) {
        MobHealthBar bar = bars.remove(entityId);
        if (bar != null) {
            WorldContext.remove(bar);
        }
    }

    private void removeStale() {
        if (bars.isEmpty()) return;

        World world = Enginex.getWorld();
        Iterator<MobHealthBar> iterator = bars.values().iterator();
        while (iterator.hasNext()) {
            MobHealthBar bar = iterator.next();
            if (!Objects.equals(bar.getEntity().getWorld(), world)) {
                iterator.remove();
                WorldContext.remove(bar);
            }
        }
    }

    private static boolean isMob(Entity entity) {
        return entity instanceof EntityLivingBase && entity.getCustomNbt().hasKey(MobNbt.DISPLAY_NAME);
    }

}
