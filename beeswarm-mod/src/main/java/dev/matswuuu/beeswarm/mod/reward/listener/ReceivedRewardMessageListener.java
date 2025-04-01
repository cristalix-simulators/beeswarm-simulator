package dev.matswuuu.beeswarm.mod.reward.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.reward.RewardScreen;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.val;

@Component
public class ReceivedRewardMessageListener implements MessageListener<AdvancedByteBuf> {

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.REWARD_SCREEN_OPEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val title = object.readString();
        val honey = object.readLong();
        val items = object.readMap(String.class, Long.class);
        new RewardScreen(title, honey, items).open();
    }

}
