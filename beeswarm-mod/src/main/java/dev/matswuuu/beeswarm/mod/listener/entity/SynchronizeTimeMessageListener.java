package dev.matswuuu.beeswarm.mod.listener.entity;

import dev.matswuuu.beeswarm.ModTransferChannel;

import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
public class SynchronizeTimeMessageListener implements MessageListener<Long> {

    @Override
    public Class<Long> getObjectType() {
        return long.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.ENTITY_SYNCHRONIZE_TIME;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, Long object) {
        val difference = Math.abs(TimeUtil.currentTimeMillis - object);
        if (difference > 1_000) TimeUtil.currentTimeMillis = object;
    }

}
