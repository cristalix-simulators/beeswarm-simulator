package dev.matswuuu.beeswarm.listener.amulet.upgrade;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.upgrade.GamePlayerUpgradeAmuletPacket;
import dev.matswuuu.beeswarm.packet.amulet.upgrade.GamePlayerUpgradeSwitchPacket;
import dev.matswuuu.beeswarm.service.amulet.upgrade.AmuletUpgradeService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerUpgradeScreenSwitchAmuletMessageListener
        implements MessageListener<GamePlayerUpgradeSwitchPacket> {

    AmuletUpgradeService amuletUpgradeService;

    @Override
    public String getChannel() {
        return ModTransferChannel.AMULET_UPGRADE_SCREEN_SWITCH;
    }

    @Override
    public void onPacketReceived(GamePlayerUpgradeSwitchPacket packet) {
        User gamePlayer = packet.getGamePlayer();
        var amuletType = packet.getAmuletType();
        var amulet = gamePlayer.getAmulets().get(amuletType);
        amuletUpgradeService.updateUpgradeScreen(gamePlayer, amulet);
    }

}
