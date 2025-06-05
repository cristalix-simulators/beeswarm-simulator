package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.battlepass.PlayerBuyBattlePassEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerBuyBattlePassEventListener
        implements BukkitEventListener<PlayerBuyBattlePassEvent> {

    DonateService donateService;

    @Override
    public void onEvent(PlayerBuyBattlePassEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var battlePassData = gamePlayer.getBattlePassData();

        if (battlePassData.getTiers().contains(BattlePassConfiguration.DONATE_TIER)) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_ALREADY_YOU);
            return;
        }

        var future = donateService.buy(player, "donate-battle-pass", 1).thenAccept(result -> {
            if (result.isSuccess()) battlePassData.getTiers().add(BattlePassConfiguration.DONATE_TIER);
        });
        event.setUpdateFuture(future);
    }

}
