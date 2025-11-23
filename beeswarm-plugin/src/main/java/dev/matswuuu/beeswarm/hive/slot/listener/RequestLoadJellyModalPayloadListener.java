package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.item.jelly.JellyManager;
import dev.matswuuu.beeswarm.payload.hive.jelly.LoadJellyModalPayload;
import dev.matswuuu.beeswarm.payload.hive.jelly.RequestLoadJellyModalPayload;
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

import java.util.HashMap;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RequestLoadJellyModalPayloadListener
        implements PayloadListener<RequestLoadJellyModalPayload> {

    JellyManager jellyManager;
    MessageService messageService;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_JELLY_MODAL_REQUEST;
    }

    @Override
    public void onMessage(Player player, RequestLoadJellyModalPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var beeIndex = payload.getBeeIndex();
        var itemName = payload.getItemName();

        var bee = gamePlayer.getBees().get(beeIndex);
        if (bee == null) {
            log.warn("VIOLATION. Received null bee from player '{}' with payload '{}'", gamePlayer.getId(), payload);
            return;
        }

        var item = gamePlayer.<Jelly>getItem(itemName);
        if (item == null) {
            log.warn("VIOLATION. Received null item from player '{}' with payload '{}'", gamePlayer.getId(), payload);
            return;
        }

        var rarityProbability = new HashMap<Rarity, Double>();
        for (var rarity : item.getChances().keySet()) {
            var probability = jellyManager.getTransformProbability(gamePlayer, item, rarity);
            rarityProbability.put(rarity, probability);
        }
        var giftedProbability = jellyManager.getGiftedProbability(gamePlayer, item);

        var sendPayload = new LoadJellyModalPayload(
                beeIndex,
                itemName,
                item.getAmount(),
                rarityProbability,
                giftedProbability
        );
        messageService.send(player, MessageChannel.HIVE_SLOT_JELLY_MODAL_LOAD,
                sendPayload, JsonMessageSerializer.class);
    }

}
