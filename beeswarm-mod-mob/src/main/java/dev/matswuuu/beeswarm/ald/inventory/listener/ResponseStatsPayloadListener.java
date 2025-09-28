package dev.matswuuu.beeswarm.ald.inventory.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.ald.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.ald.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.payload.inventory.stats.ResponseStatsPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ResponseStatsPayloadListener
        implements PayloadListener<ResponseStatsPayload> {

    DynamicElementService dynamicElementService;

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
        dynamicElementService.onUpdate(StatScrollView.ID, payload.getStatMap());
    }

}
