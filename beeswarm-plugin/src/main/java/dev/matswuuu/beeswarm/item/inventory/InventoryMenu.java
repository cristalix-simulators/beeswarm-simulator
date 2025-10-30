package dev.matswuuu.beeswarm.item.inventory;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.item.inventory.payload.OpenInventoryPayload;
import dev.matswuuu.beeswarm.payload.item.inventory.UpdateItemInventoryPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryMenu {

    MessageService messageService;

    public void open(User gamePlayer) {
        var vipUntil = gamePlayer.getVipUntil();
        var perks = gamePlayer.getSubscriptions().keySet();
        var equipment = gamePlayer.getEquipment().values().stream()
                .map(itemName -> gamePlayer.getItems().get(itemName))
                .toList();
        var amulets = gamePlayer.getAmulets().values();
        var items = gamePlayer.getItems().values().stream()
                .filter(item -> item instanceof Inventoriable)
                .toList();

        var player = gamePlayer.getPlayer();
        var payload = OpenInventoryPayload.builder()
                .vipUntil(vipUntil)
                .perks(perks)
                .equipment(equipment)
                .amulets(amulets)
                .items(items)
                .build();
        messageService.send(player, MessageChannel.INVENTORY_OPEN, payload, JsonMessageSerializer.class);
    }

    public void updateItem(User gamePlayer, String itemName) {
        var item = gamePlayer.getItems().get(itemName);
        var payload = new UpdateItemInventoryPayload(item);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.INVENTORY_UPDATE_ITEM,
                payload, JsonMessageSerializer.class);
    }

}
