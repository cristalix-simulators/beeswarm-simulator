package dev.matswuuu.beeswarm.stat.listener.subscriber;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.stat.message.StatSubscribersMessage;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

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
        var playerId = message.getPlayer().getUniqueId();
        var stats = message.getStats();
        for (var stat : stats) {
            statService.subscribe(playerId, stat);
        }
    }

}
