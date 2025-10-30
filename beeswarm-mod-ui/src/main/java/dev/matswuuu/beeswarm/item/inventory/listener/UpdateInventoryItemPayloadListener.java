package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.payload.item.inventory.UpdateItemInventoryPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UpdateInventoryItemPayloadListener
        implements PayloadListener<UpdateItemInventoryPayload> {

    InventoryScreenManager inventoryMenu;

    @Override
    public Class<UpdateItemInventoryPayload> getObjectType() {
        return UpdateItemInventoryPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.INVENTORY_UPDATE_ITEM;
    }

    @Override
    public void onMessageReceived(UpdateItemInventoryPayload payload) {
        val menu = inventoryMenu.getInventoryMenu();
        val item = payload.getItem();
        menu.updateItem(item);
    }

}
