package dev.matswuuu.beeswarm.listener.amulet.equip;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.GamePlayerDeclineAmuletPacket;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDeclineAmuletPacketListener implements MessageListener<GamePlayerDeclineAmuletPacket> {

    AmuletService amuletService;

    @Override
    public String getChannel() {
        return ModTransferChannel.NEW_AMULET_DECLINE;
    }

    @Override
    public void onPacketReceived(GamePlayerDeclineAmuletPacket packet) {
        var playerId = packet.getPlayer().getUniqueId();
        amuletService.declineAmulet(playerId);
    }

}
