package dev.matswuuu.beeswarm.hive.info.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import dev.matswuuu.beeswarm.hive.info.HiveInfoMenu;
import dev.matswuuu.beeswarm.hive.info.payload.HiveInfoSharePayload;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NumberFormatter;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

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
