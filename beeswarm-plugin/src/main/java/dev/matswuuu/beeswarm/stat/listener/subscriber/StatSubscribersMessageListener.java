package dev.matswuuu.beeswarm.stat.listener.subscriber;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.message.StatSubscribersMessage;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatSubscribersMessageListener
        implements MessageListener<StatSubscribersMessage> {

    StatService statService;

    @Override
    public String getChannel() {
        return MessageChannel.STAT_SUBSCRIBERS;
    }

    @Override
    public void onPacketReceived(StatSubscribersMessage message) {
        var gamePlayer = message.<User>getGamePlayer();
        var playerId = message.getPlayer().getUniqueId();
        var subscribedStats = message.getStats();
        for (var stat : subscribedStats) {
            statService.subscribe(playerId, stat);
        }

        var stats = gamePlayer.getStatMap().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getValue()));
        statService.invokeSubscriber(gamePlayer.getId(), stats);
    }

}
