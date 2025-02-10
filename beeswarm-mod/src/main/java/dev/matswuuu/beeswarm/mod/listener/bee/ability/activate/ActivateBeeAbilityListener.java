package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.val;

@Component
public class ActivateBeeAbilityListener implements MessageListener<AdvancedByteBuf> {

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_ABILITY_ACTIVATE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val name = object.readString();
        new BeeAbilityActivateEvent(name, object).call();
    }

}
