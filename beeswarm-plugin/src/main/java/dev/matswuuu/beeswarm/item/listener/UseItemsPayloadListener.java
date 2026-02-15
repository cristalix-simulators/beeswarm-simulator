package dev.matswuuu.beeswarm.item.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.UsableItemService;
import dev.matswuuu.beeswarm.payload.item.UpdateAutoItemUsePayload;
import dev.matswuuu.beeswarm.payload.item.UseItemsPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UseItemsPayloadListener implements PayloadListener<UseItemsPayload> {

    UsableItemService usableItemService;
    MessageService messageService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.USE_ITEMS;
    }

    @Override
    public void onMessage(Player player, UseItemsPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var playerItems = gamePlayer.getItems();
        var itemMap = payload.getItemMap();

        var removedItems = new HashSet<String>();
        for (var e : itemMap.entrySet()) {
            var itemName = e.getKey();
            var item = playerItems.get(itemName);
            if (item == null) {
                removedItems.add(itemName);
                continue;
            }

            var amount = Math.min(item.getAmount(), e.getValue());
            usableItemService.useItem(gamePlayer, item, (int) amount);
        }

        var sendPayload = new UpdateAutoItemUsePayload(removedItems);
        messageService.send(player, MessageChannel.UPDATE_AUTO_ITEM_USE,
                sendPayload, JsonMessageSerializer.class);
    }

}
