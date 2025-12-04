package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.payload.RequestStatsPayload;
import dev.matswuuu.beeswarm.payload.item.inventory.ResponseStatsPayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RequestStatsPayloadListener implements PayloadListener<RequestStatsPayload> {

    StatService statService;
    MessageService messageService;

    @Override
    public String getChannel() {
        return MessageChannel.STATS_REQUEST;
    }

    @Override
    public void onMessage(Player player, RequestStatsPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var statMap = gamePlayer.getStatMap().get();
        var minValues = statService.getMinValues();
        var maxValues = statService.getMaxValues();

        var sendPayload = new ResponseStatsPayload(minValues, maxValues, statMap);
        messageService.send(player, MessageChannel.STATS_RECEIVE, sendPayload, JsonMessageSerializer.class);
    }

}
