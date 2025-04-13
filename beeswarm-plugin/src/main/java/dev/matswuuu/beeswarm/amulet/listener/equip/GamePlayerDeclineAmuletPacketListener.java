package dev.matswuuu.beeswarm.amulet.listener.equip;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.message.GamePlayerDeclineAmuletPacket;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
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
        return MessageChannel.NEW_AMULET_DECLINE;
    }

    @Override
    public void onPacketReceived(GamePlayerDeclineAmuletPacket packet) {
        var gamePlayer = packet.<User>getGamePlayer();
        amuletService.declineAmulet(gamePlayer);
    }

}
