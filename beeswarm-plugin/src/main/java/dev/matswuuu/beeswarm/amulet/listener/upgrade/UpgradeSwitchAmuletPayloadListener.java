package dev.matswuuu.beeswarm.amulet.listener.upgrade;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.menu.AmuletUpgradeMenu;
import dev.matswuuu.beeswarm.payload.amulet.upgrade.UpgradeAmuletPayload;
import dev.matswuuu.beeswarm.payload.amulet.upgrade.UpgradeSwitchPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UpgradeSwitchAmuletPayloadListener implements PayloadListener<UpgradeSwitchPayload> {

    AmuletUpgradeMenu amuletUpgradeMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.AMULET_UPGRADE_SCREEN_SWITCH;
    }

    @Override
    public void onMessage(Player player, UpgradeSwitchPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var amuletType = payload.getAmuletType();
        var amulet = gamePlayer.getAmulets().get(amuletType);
        amuletUpgradeMenu.update(gamePlayer, amulet);
    }

}
