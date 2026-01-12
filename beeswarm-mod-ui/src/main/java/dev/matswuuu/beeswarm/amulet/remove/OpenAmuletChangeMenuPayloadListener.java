package dev.matswuuu.beeswarm.amulet.remove;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.remove.OpenAmuletRemoveMenuPayload;
import dev.matswuuu.beeswarm.payload.item.change.OpenModifierChangeMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class OpenAmuletChangeMenuPayloadListener
        implements PayloadListener<OpenAmuletRemoveMenuPayload> {

    @Override
    public Class<OpenAmuletRemoveMenuPayload> getObjectType() {
        return OpenAmuletRemoveMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_REMOVE_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenAmuletRemoveMenuPayload payload) {
        val amulets = payload.getAmulets();
        val rewards = payload.getRewards();
        new AmuletChangeMenu(amulets, rewards).open();
    }

}
