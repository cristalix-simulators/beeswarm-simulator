package dev.matswuuu.beeswarm.nametag;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import dev.xdark.clientapi.event.entity.EntitySpawn;
import dev.xdark.clientapi.event.render.NameTemplateRender;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.FontRenderer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NameTagManager implements Manager {

    Map<UUID, CarvedRectangle> nameTags = new HashMap<>();
    EntityManager entityManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(EntitySpawn.class, event -> {
            val entity = event.getEntity();
            val uuid = entity.getUniqueID();
            WorldContext.remove(nameTags.remove(uuid));

            val nameTag = new NameTag(entity);
            AbstractEntity<?, ?> abstractEntity = entityManager.getEntity(uuid);
            if (abstractEntity instanceof EnemyMob) nameTag.setOffsetY(-14);

            nameTags.put(uuid, nameTag);
            WorldContext.add(nameTag);
        });
        Enginex.registerEvent(EntityDespawn.class, event -> {
            var nameTag = nameTags.remove(event.getEntity().getUniqueID());
            WorldContext.remove(nameTag);
        });
        Enginex.registerEvent(NameTemplateRender.class, event -> event.setCancelled(true));
    }

}
