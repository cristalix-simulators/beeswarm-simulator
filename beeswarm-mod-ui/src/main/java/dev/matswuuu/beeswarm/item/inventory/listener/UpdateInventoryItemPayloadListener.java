package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.item.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.item.inventory.payload.OpenInventoryPayload;
import dev.matswuuu.beeswarm.payload.inventory.UpdateItemInventoryPayload;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.stream.Collectors;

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
