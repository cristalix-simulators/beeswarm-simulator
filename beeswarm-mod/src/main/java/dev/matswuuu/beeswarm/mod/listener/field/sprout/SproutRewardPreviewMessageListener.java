package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.field.sprout.SproutService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

public class SproutRewardPreviewMessageListener implements MessageListener<AdvancedByteBuf> {

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_REWARDS_PREVIEW;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {

    }

}
