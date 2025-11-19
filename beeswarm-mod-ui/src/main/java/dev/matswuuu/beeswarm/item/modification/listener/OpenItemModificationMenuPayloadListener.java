package dev.matswuuu.beeswarm.item.modification.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.modification.ItemModificationMenu;
import dev.matswuuu.beeswarm.item.modification.payload.OpenItemModificationMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenItemModificationMenuPayloadListener
        implements PayloadListener<OpenItemModificationMenuPayload> {

    @Override
    public Class<OpenItemModificationMenuPayload> getObjectType() {
        return OpenItemModificationMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.OPEN_ITEM_MODIFICATION_MENU;
    }

    @Override
    public void onMessageReceived(OpenItemModificationMenuPayload payload) {
        val modifiableItem = payload.getModifiableItem();
        val modifiers = payload.getItemModifiers();
        modifiers.addAll(modifiableItem.getModifiers().values());
        val donateSlot = payload.isDonateSlot();
        new ItemModificationMenu(modifiableItem, modifiers, donateSlot).open();
    }

}
