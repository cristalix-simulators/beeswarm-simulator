package dev.matswuuu.beeswarm.item.change.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.change.ModifierChangeMenu;
import dev.matswuuu.beeswarm.payload.item.change.OpenModifierChangeMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenModifierChangeMenuPayloadListener
        implements PayloadListener<OpenModifierChangeMenuPayload> {

    @Override
    public Class<OpenModifierChangeMenuPayload> getObjectType() {
        return OpenModifierChangeMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.OPEN_MODIFIER_CHANGE_MENU;
    }

    @Override
    public void onMessageReceived(OpenModifierChangeMenuPayload payload) {
        val modifiers = payload.getModifiers();
        val rewards = payload.getRewards();
        new ModifierChangeMenu(modifiers, rewards).open();
    }

}
