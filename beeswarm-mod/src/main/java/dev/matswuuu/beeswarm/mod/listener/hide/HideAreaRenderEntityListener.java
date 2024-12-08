package dev.matswuuu.beeswarm.mod.listener.hide;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.hide.HideService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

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
