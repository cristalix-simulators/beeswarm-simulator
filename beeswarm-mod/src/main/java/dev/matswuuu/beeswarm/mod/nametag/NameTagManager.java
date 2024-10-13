package dev.matswuuu.beeswarm.mod.nametag;

import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.render.NameTemplateRender;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NameTagManager implements Manager {

    Map<UUID, CarvedRectangle> nameTags = new HashMap<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            for (val nameTag : nameTags.values())
                WorldContext.remove(nameTag);
            nameTags.clear();
        });

        Enginex.registerEvent(NameTemplateRender.class, event -> event.setCancelled(true));
    }

    @Override
    public void initialize() {
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            var oldNameTags = new HashMap<>(nameTags);
            nameTags.clear();

            for (val entity : Enginex.getWorld().getLoadedEntityList()) {
                if (entity instanceof  EntityPlayer) continue;

                val uuid = entity.getUniqueID();
                if (oldNameTags.containsKey(uuid)) {
                    nameTags.put(uuid, oldNameTags.get(uuid));
                    continue;
                }

                if (!entity.getAlwaysRenderNameTagForRender() ||
                        Objects.equals(entity, Enginex.getPlayer())) continue;

                val nameTag = new NameTag(entity);
                nameTags.put(uuid, nameTag);
                WorldContext.add(nameTag);
            }

            for (var e : oldNameTags.entrySet())
                if (!nameTags.containsKey(e.getKey())) WorldContext.remove(e.getValue());
        }, 0, 500, TimeUnit.MILLISECONDS);
    }

}
