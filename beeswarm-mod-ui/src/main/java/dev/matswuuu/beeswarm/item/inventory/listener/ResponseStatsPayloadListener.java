package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.payload.item.inventory.ResponseStatsPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ResponseStatsPayloadListener
        implements PayloadListener<ResponseStatsPayload> {

    InventoryScreenManager screenManager;

    @Override
    public Class<ResponseStatsPayload> getObjectType() {
        return ResponseStatsPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.STATS_RECEIVE;
    }

    @Override
    public void onMessageReceived(ResponseStatsPayload payload) {
        val inventoryMenu = screenManager.getInventoryMenu();
        val statsScroll = inventoryMenu.getStatScroll();
        val statMap = payload.getStatMap();
        statsScroll.update(statMap);
    }

}
