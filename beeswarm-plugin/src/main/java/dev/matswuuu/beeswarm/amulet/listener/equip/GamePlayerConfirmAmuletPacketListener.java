package dev.matswuuu.beeswarm.amulet.listener.equip;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.message.GamePlayerAcceptAmuletPacket;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerConfirmAmuletPacketListener implements MessageListener<GamePlayerAcceptAmuletPacket> {

    AmuletService amuletService;

    @Override
    public String getChannel() {
        return MessageChannel.NEW_AMULET_CONFIRM;
    }

    @Override
    public void onPacketReceived(GamePlayerAcceptAmuletPacket packet) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(packet.getPlayer());
        amuletService.confirmAmulet(gamePlayer);
    }

}
