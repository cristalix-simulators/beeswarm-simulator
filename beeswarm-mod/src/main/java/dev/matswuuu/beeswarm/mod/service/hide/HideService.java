package dev.matswuuu.beeswarm.mod.service.hide;

import dev.matswuuu.beeswarm.mod.data.world.hidearea.HideArea;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.AbstractClientPlayer;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.render.EntityRender;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HideService implements Manager {

    Collection<HideArea> areas = new HashSet<>();
    Collection<Integer> hidden = new HashSet<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> hidden.clear());
        Enginex.registerEvent(EntityRender.class, event -> {
            val entityId = event.getEntity().getEntityId();
            event.setCancelled(hidden.contains(entityId));
        });
    }

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(1, self -> {
            for (val entity : Enginex.getWorld().getLoadedEntityList()) {
                if (!(entity instanceof EntityPlayer)) continue;
                if (Objects.equals(entity, Enginex.getPlayer())) continue;

                val entityId = entity.getEntityId();
                if (entityId < 0) continue;

                val hide = areas.stream()
                        .anyMatch(e -> e.isInArea(entity.getX(), entity.getY(), entity.getZ()));
                if (hide) {
                    entity.setInvisible(true);
                    hidden.add(entityId);
                } else {
                    entity.setInvisible(false);
                    hidden.remove(entityId);
                }
            }
        });
    }

}
