package dev.matswuuu.beeswarm.listener.amulet.upgrade;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.packet.amulet.upgrade.GamePlayerUpgradeAmuletPacket;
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
public class GamePlayerUpgradeAmuletMessageListener
        implements MessageListener<GamePlayerUpgradeAmuletPacket> {

    AmuletUpgradeService amuletUpgradeService;

    @Override
    public String getChannel() {
        return ModTransferChannel.AMULET_UPGRADE;
    }

    @Override
    public void onPacketReceived(GamePlayerUpgradeAmuletPacket packet) {
        User gamePlayer = packet.getGamePlayer();
        var amuletType = packet.getAmuletType();
        var amulet = gamePlayer.getAmulets().get(amuletType);

        var newAmulet = amuletUpgradeService.upgradeAmulet(gamePlayer, amulet);
        if (newAmulet != null) {
            amuletUpgradeService.updateUpgradeScreen(gamePlayer, newAmulet);
        }
    }

}
