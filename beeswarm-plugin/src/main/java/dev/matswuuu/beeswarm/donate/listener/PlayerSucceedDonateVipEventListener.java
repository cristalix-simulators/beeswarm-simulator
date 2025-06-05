package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.player.vip.VipService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.event.PlayerSucceedDonateEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.wada.util.Color;

import java.time.Duration;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSucceedDonateVipEventListener
        implements BukkitEventListener<PlayerSucceedDonateEvent> {

    VipService vipService;
    BeeSwarmGamePlayerService playerService;
    ITabService tabService;

    @Override
    public void onEvent(PlayerSucceedDonateEvent event) {
        var itemProperties = event.getItemProperties();
        if (itemProperties.getCategory() != TransactionCategory.SUBSCRIPTION) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var duration = Duration.parse(event.getItemKey().replace("vip-", "")).toMillis();
        var vipUntil = gamePlayer.getVipUntil() == 0 ? System.currentTimeMillis() : gamePlayer.getVipUntil();
        gamePlayer.setVipUntil(vipUntil + duration);

        vipService.initVip(gamePlayer);
        playerService.updatePlayerData(gamePlayer, PlayerData.VIP);

        var playerId = gamePlayer.getId();
        tabService.getTabView(playerId).getFormattedComponent(playerId).thenAccept(component ->
                MessageUtil.sendAll(Color.LIGHT_ORANGE, I18N.BEESWARM_CHAT_MESSAGE_BECAME_VIP, component.toLegacyText())
        );
    }

}
