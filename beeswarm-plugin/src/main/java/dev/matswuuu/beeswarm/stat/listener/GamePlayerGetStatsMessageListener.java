package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.message.stat.GetStatsPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerGetStatsMessageListener
        implements MessageListener<GetStatsPacket> {

    @Override
    public String getChannel() {
        return MessageChannel.STATS_REQUEST;
    }

    @Override
    public void onPacketReceived(GetStatsPacket packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var stats = gamePlayer.getStatMap().values();
        ModTransferManager.get().send(MessageChannel.STATS_RECEIVE, gamePlayer, stats);
    }

}
