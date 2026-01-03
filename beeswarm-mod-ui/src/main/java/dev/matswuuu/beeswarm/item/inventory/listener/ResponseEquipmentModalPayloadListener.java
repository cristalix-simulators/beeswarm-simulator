package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.payload.item.inventory.ResponseEquipmentModalPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ResponseEquipmentModalPayloadListener
        implements PayloadListener<ResponseEquipmentModalPayload> {

    InventoryScreenManager screenManager;

    @Override
    public Class<ResponseEquipmentModalPayload> getObjectType() {
        return ResponseEquipmentModalPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.RESPONSE_EQUIPMENT_MODAL;
    }

    @Override
    public void onMessageReceived(ResponseEquipmentModalPayload payload) {
        val inventoryMenu = screenManager.getInventoryMenu();
        val equipped = payload.getEquipped();
        val items = payload.getItems();
        inventoryMenu.getEquipmentModal().setItems(equipped, items);
    }

}
