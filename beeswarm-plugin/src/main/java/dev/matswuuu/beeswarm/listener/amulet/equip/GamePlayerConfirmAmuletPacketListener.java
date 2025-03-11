package dev.matswuuu.beeswarm.listener.amulet.equip;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.GamePlayerDeclineAmuletPacket;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerConfirmAmuletPacketListener implements MessageListener<GamePlayerDeclineAmuletPacket> {

    AmuletService amuletService;

    @Override
    public String getChannel() {
        return ModTransferChannel.NEW_AMULET_CONFIRM;
    }

    @Override
    public void onPacketReceived(GamePlayerDeclineAmuletPacket packet) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(packet.getPlayer());
        amuletService.confirmAmulet(gamePlayer);
    }

}
