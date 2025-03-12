package dev.matswuuu.beeswarm.listener.amulet.history;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.GamePlayerRestoreAmuletPacket;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.amulet.history.AmuletHistoryService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerRestoreAmuletMessageListener
        implements MessageListener<GamePlayerRestoreAmuletPacket> {

    AmuletHistoryService amuletHistoryService;

    @Override
    public String getChannel() {
        return ModTransferChannel.AMULET_RESTORE;
    }

    @Override
    public void onPacketReceived(GamePlayerRestoreAmuletPacket packet) {
        User gamePlayer = packet.getGamePlayer();
        var amuletIndex = packet.getAmuletIndex();
        amuletHistoryService.restoreAmulet(gamePlayer, amuletIndex);
    }

}
