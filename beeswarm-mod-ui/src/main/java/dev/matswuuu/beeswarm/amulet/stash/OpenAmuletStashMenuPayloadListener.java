package dev.matswuuu.beeswarm.amulet.stash;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.stash.OpenAmuletStashMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenAmuletStashMenuPayloadListener
        implements PayloadListener<OpenAmuletStashMenuPayload> {

    @Override
    public Class<OpenAmuletStashMenuPayload> getObjectType() {
        return OpenAmuletStashMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_STASH_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenAmuletStashMenuPayload payload) {
        val current = payload.getCurrentAmulets();
        val stash = payload.getStashAmulets();
        new AmuletStashMenu(current, stash).open();
    }

}
