package dev.matswuuu.beeswarm.hive.info.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hive.info.HiveInfoMenu;
import dev.matswuuu.beeswarm.hive.info.payload.HiveInfoSharePayload;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveInfoSharePayloadListener implements PayloadListener<HiveInfoSharePayload> {

    HiveInfoMenu hiveInfoMenu;

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_INFO_MENU_SHARE;
    }

    @Override
    public void onMessage(Player player, HiveInfoSharePayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        hiveInfoMenu.shareHive(gamePlayer);
    }

}
