package dev.matswuuu.beeswarm.mod.nametag;

import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.NameTag;
import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.render.NameTemplateRender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NameTagManager implements Manager {

    Map<UUID, CarvedRectangle> nameTags = new HashMap<>();

    @AutowiredBean
    EntityManager entityManager;

    private void onWorldChange(WorldChangeEvent event) {
        for (val nameTag : nameTags.values())
            WorldContext.remove(nameTag);
        nameTags.clear();
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, this::onWorldChange);
        Enginex.registerEvent(NameTemplateRender.class, event -> event.setCancelled(true));
    }

    @Override
    public void initialize() {
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val oldNameTags = new HashMap<>(nameTags);
            nameTags.clear();

            for (val entity : entityManager.getEntities(EnemyMob.class)) {
                val uuid = entity.getUuid();
                if (oldNameTags.containsKey(uuid)) {
                    nameTags.put(uuid, oldNameTags.get(uuid));
                    continue;
                }

                val nameTag = new NameTag(entity.getRenderEntity());
                nameTags.put(uuid, nameTag);
                WorldContext.add(nameTag);
            }

            for (val e : oldNameTags.entrySet())
                if (!nameTags.containsKey(e.getKey())) WorldContext.remove(e.getValue());
        }, 0, 500, TimeUnit.MILLISECONDS);
    }

}
