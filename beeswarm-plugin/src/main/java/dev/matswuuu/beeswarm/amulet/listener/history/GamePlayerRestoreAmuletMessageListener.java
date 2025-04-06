package dev.matswuuu.beeswarm.amulet.listener.history;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.message.GamePlayerRestoreAmuletPacket;
import dev.matswuuu.beeswarm.amulet.service.history.AmuletHistoryService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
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
        return MessageChannel.AMULET_RESTORE;
    }

    @Override
    public void onPacketReceived(GamePlayerRestoreAmuletPacket packet) {
        User gamePlayer = packet.getGamePlayer();
        var amuletIndex = packet.getAmuletIndex();
        amuletHistoryService.restoreAmulet(gamePlayer, amuletIndex);
    }

}
