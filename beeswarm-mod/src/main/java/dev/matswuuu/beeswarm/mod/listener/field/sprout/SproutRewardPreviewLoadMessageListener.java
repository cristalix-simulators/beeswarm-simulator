package dev.matswuuu.beeswarm.mod.listener.field.sprout;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import dev.matswuuu.beeswarm.mod.element.reward.ItemRewardScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.val;

import java.util.Collection;

public class SproutRewardPreviewLoadMessageListener implements MessageListener<Sprout.SproutRewardItem> {

    @Override
    public Class<Sprout.SproutRewardItem> getObjectType() {
        return Sprout.SproutRewardItem.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SPROUT_REWARDS_PREVIEW_LOAD;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<Sprout.SproutRewardItem> object) {
        new ItemRewardScreen()
                .setTitle(I18N.BEESWARM_FIELD_SPROUT_REWARD_PREVIEW_SCREEN_TITLE)
                .addItems(object)
                .open();
    }

}
