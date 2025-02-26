package dev.matswuuu.beeswarm.listener.stat;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.stat.GetStatsPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class GamePlayerGetStatsMessageListener
        implements MessageListener<GetStatsPacket> {

    @Override
    public String getChannel() {
        return ModTransferChannel.STATS_GET;
    }

    @Override
    public void onPacketReceived(GetStatsPacket packet) {
        var gamePlayer = packet.<User>getGamePlayer();
//        gamePlayer.getStatMap().entrySet().stream()
//                .map(e -> Map.entry(e.getKey(), e.getValue().getValue()))
//                .collect(Collectors.toMap())
    }

}
