package dev.matswuuu.beeswarm.item.modification.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.modification.ItemModificationSelectionMenu;
import dev.matswuuu.beeswarm.item.modification.payload.OpenItemModificationSelectionMenuPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenItemModificationSelectionMenuPayloadListener
        implements PayloadListener<OpenItemModificationSelectionMenuPayload> {

    @Override
    public Class<OpenItemModificationSelectionMenuPayload> getObjectType() {
        return OpenItemModificationSelectionMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.OPEN_ITEM_MODIFICATION_SELECTION_MENU;
    }

    @Override
    public void onMessageReceived(OpenItemModificationSelectionMenuPayload payload) {
        val equipmentMap = payload.getEquipmentMap();
        new ItemModificationSelectionMenu(equipmentMap).open();
    }

}
