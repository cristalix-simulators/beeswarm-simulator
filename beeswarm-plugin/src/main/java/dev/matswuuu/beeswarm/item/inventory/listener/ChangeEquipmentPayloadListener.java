package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.equipable.EquipmentService;
import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.payload.item.inventory.ChangeEquipmentPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChangeEquipmentPayloadListener
        implements PayloadListener<ChangeEquipmentPayload> {

    EquipmentService equipmentService;
    InventoryMenu inventoryMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.CHANGE_EQUIPMENT;
    }

    @Override
    public void onMessage(Player player, ChangeEquipmentPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var itemName = payload.getItemName();
        equipmentService.equipItem(gamePlayer, itemName);
        inventoryMenu.open(gamePlayer);
    }

}
