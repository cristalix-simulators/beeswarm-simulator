package dev.matswuuu.beeswarm.hive.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.jelly.JellyManager;
import dev.matswuuu.beeswarm.payload.hive.jelly.UseJellyPayload;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UseJellyPayloadListener
        implements PayloadListener<UseJellyPayload> {

    JellyManager jellyManager;
    BeeSwarmGamePlayerService playerService;
    HiveSlotMenu hiveSlotMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_USE_JELLY;
    }

    @Override
    public void onMessage(Player player, UseJellyPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);

        var beeIndex = payload.getBeeIndex();
        var bee = gamePlayer.getBees().get(beeIndex);
        if (bee == null) {
            log.warn("VIOLATION. Player '{}' does not have bee with index '{}'", gamePlayer.getId(), payload.getBeeIndex());
            return;
        }

        var item = gamePlayer.<Jelly>getItem(payload.getItemName());
        if (item == null) {
            log.warn("VIOLATION. Player '{}' does not have item '{}'", gamePlayer.getId(), payload.getItemName());
            return;
        }

        var amount = payload.getAmount();
        if (item.getAmount() < amount) {
            log.warn("VIOLATION. Player '{}' has less item '{}'", gamePlayer.getId(), amount);
            return;
        }

        var usedAmount = jellyManager.transformBee(gamePlayer, bee, item, amount, payload.getSettings());
        playerService.addItem(gamePlayer, item, -usedAmount);
        hiveSlotMenu.open(gamePlayer, beeIndex);
    }

}
