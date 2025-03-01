package dev.matswuuu.beeswarm.mod.listener.stat;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.screen.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatsReceiveMessageListener
        implements MessageListener<Stat> {

    DynamicElementService dynamicElementService;

    @Override
    public Class<Stat> getObjectType() {
        return Stat.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.STATS_RECEIVE;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<Stat> object) {
        dynamicElementService.onLoad(StatScrollView.ID, object);
    }

}
