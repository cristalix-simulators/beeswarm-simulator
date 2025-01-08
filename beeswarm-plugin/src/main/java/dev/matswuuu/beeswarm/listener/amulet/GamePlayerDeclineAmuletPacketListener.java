package dev.matswuuu.beeswarm.listener.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.GamePlayerDeclineAmuletPacket;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;

public class GamePlayerDeclineAmuletPacketListener implements MessageListener<GamePlayerDeclineAmuletPacket> {

    @Override
    public String getChannel() {
        return ModTransferChannel.NEW_AMULET_DECLINE;
    }

    @Override
    public void onPacketReceived(GamePlayerDeclineAmuletPacket packet) {

    }

}
