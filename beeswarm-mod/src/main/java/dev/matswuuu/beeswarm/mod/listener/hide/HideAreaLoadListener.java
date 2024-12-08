package dev.matswuuu.beeswarm.mod.listener.hide;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.world.hidearea.HideArea;
import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.service.hide.HideService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaLoadListener implements MessageListener<HideArea> {

    @AutowiredBean
    HideService hideService;

    @Override
    public Class<HideArea> getObjectType() {
        return HideArea.class;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIDE_AREAS_LOAD;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<HideArea> object) {
        hideService.getAreas().addAll(object);
    }

}
