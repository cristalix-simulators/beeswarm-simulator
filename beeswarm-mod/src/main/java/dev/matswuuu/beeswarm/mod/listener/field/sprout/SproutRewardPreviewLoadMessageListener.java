package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.element.reward.ItemRewardScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.val;

public class SproutRewardPreviewLoadMessageListener implements MessageListener<AdvancedByteBuf> {

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_REWARDS_PREVIEW_LOAD;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val fieldName = object.readString();
        val items = context.readCollection(object, Sprout.SproutRewardItem.class);

        new ItemRewardScreen()
                .setTitle(I18N)
                .addItems(items)
                .open();
    }

}
