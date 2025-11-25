package dev.matswuuu.beeswarm.amulet.remove.stash;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.remove.OpenAmuletRemoveMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenAmuletRemoveMenuPayloadListener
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
        val current = payload.getCurrentAmulets();
        new AmuletRemoveMenu(current).open();
    }

}
