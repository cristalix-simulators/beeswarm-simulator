package dev.matswuuu.beeswarm.listener.stat;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.stat.GetStatsPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class GamePlayerGetStatsMessageListener
        implements MessageListener<GetStatsPacket> {

    @Override
    public String getChannel() {
        return ModTransferChannel.STATS_REQUEST;
    }

    @Override
    public void onPacketReceived(GetStatsPacket packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        var stats = gamePlayer.getStatMap().values();
        ModTransferManager.get().send(ModTransferChannel.STATS_RECEIVE, gamePlayer, stats);
    }

}
