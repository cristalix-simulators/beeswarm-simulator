package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.visual.VisualManager;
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
import java.util.UUID;

/**
 * Draws everything the client shows for mobs: their health bars and the respawn countdowns of the
 * player's killed mobs.
 *
 * <h2>Health bars</h2>
 *
 * <p>A {@link MobHealthBar} is drawn over every mob entity in the world: a living entity whose
 * custom NBT carries {@link MobNbt#DISPLAY_NAME}. The server sends nothing else for it; the bars
 * follow the entities' own lifecycle.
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
 *
 * <h2>Respawn countdowns</h2>
 *
 * <p>As the {@link VisualManager} of {@link MobRespawnTextData}, this draws a {@link MobRespawnText}
 * for each one while the server shows it.
 */
public class MobManager implements VisualManager<MobRespawnTextData, MobRespawnText> {

    /**
     * key = entity id
     */
    private final Map<Integer, MobHealthBar> bars = new HashMap<>();
    private final Map<UUID, MobRespawnText> respawnTexts = new HashMap<>();

    @Override
    public void init() {
        // The mod may load into a world that already has mobs in it.
        Enginex.getMinecraft().execute(() -> {
            World world = Enginex.getWorld();
            if (world == null) return;

            for (Entity entity : world.getLoadedEntityList()) {
                syncHealthBar(entity);
            }
        });

        Enginex.registerEvent(EntitySpawn.class, event -> syncHealthBar(event.getEntity()));
        Enginex.registerEvent(EntityDataChange.class, event -> syncHealthBar(event.getEntity()));
        Enginex.registerEvent(EntityDespawn.class, event -> removeHealthBar(event.getEntity().getEntityId()));
        Enginex.registerEvent(GameLoop.class, event -> removeStaleHealthBars());
    }

    @Override
    public void destroy() {
        for (Integer entityId : new ArrayList<>(bars.keySet())) {
            removeHealthBar(entityId);
        }
    }

    @Override
    public String getType() {
        return MobRespawnTextData.TYPE;
    }

    @Override
    public MobRespawnText getVisualObject(UUID id) {
        return respawnTexts.get(id);
    }

    @Override
    public void add(MobRespawnTextData data) {
        MobRespawnText text = new MobRespawnText(data);
        respawnTexts.put(data.getId(), text);
        WorldContext.add(text);
    }

    @Override
    public void remove(MobRespawnText text) {
        respawnTexts.remove(text.getObjectId());
        WorldContext.remove(text);
    }

    @Override
    public void update(MobRespawnText text, MobRespawnTextData data) {
        text.applyData(data);
    }

    /**
     * Adds, updates or removes the bar of the entity to match whether it is a mob entity now.
     */
    private void syncHealthBar(Entity entity) {
        if (!isMob(entity)) {
            removeHealthBar(entity.getEntityId());
            return;
        }

        MobHealthBar bar = bars.get(entity.getEntityId());
        if (bar != null && bar.getEntity().equals(entity)) {
            bar.update();
            return;
        }

        // An entity id the client reuses for a new entity replaces the bar of the old one.
        removeHealthBar(entity.getEntityId());
        bar = new MobHealthBar((EntityLivingBase) entity);
        bars.put(entity.getEntityId(), bar);
        WorldContext.add(bar);
    }

    private void removeHealthBar(int entityId) {
        MobHealthBar bar = bars.remove(entityId);
        if (bar != null) {
            WorldContext.remove(bar);
        }
    }

    private void removeStaleHealthBars() {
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
