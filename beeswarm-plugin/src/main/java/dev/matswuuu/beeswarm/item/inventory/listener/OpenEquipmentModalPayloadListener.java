package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.Timestamped;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.payload.item.inventory.OpenEquipmentModalPayload;
import dev.matswuuu.beeswarm.payload.item.inventory.ResponseEquipmentModalPayload;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenEquipmentModalPayloadListener
        implements PayloadListener<OpenEquipmentModalPayload> {

    MessageService messageService;
    ShopService shopService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.EQUIPMENT_MODAL_OPEN;
    }

    @Override
    public void onMessage(Player player, OpenEquipmentModalPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var equipmentKey = payload.getEquipmentKey();
        var items = gamePlayer.<EquipableItem>getItems(item ->
                item instanceof EquipableItem equipableItem && equipableItem.getPart() == equipmentKey);
        var sorted = items.values().stream()
                .sorted(Comparator.comparing(item -> {
                    if (item instanceof Timestamped timestamped) {
                        return timestamped.getTimeCreated();
                    }

                    var product = shopService.getUniqueProduct(item.getName());
                    return product == null ? 0 : product.getHoneyPrice();
                }))
                .toList();
        var equipped = gamePlayer.getEquipment().get(equipmentKey);

        var sendPayload = new ResponseEquipmentModalPayload(equipped, sorted);
        messageService.send(player, MessageChannel.RESPONSE_EQUIPMENT_MODAL,
                sendPayload, JsonMessageSerializer.class);
    }

}
