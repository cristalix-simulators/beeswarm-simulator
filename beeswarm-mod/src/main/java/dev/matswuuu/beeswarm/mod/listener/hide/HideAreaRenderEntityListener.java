package dev.matswuuu.beeswarm.mod.listener.hide;

import dev.matswuuu.beeswarm.mod.service.hide.HideService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.event.render.EntityRender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaRenderEntityListener implements EventListener<EntityRender> {

    @AutowiredBean
    HideService hideService;

    @Override
    public Class<EntityRender> getEventClass() {
        return EntityRender.class;
    }

    @Override
    public void onEvent(EntityRender event) {
        val id = event.getEntity().getUniqueID();
        val cancelled = hideService.getHidden().contains(id);
        event.setCancelled(cancelled);
    }

}
