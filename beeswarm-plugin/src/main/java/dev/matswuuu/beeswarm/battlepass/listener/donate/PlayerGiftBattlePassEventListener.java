package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.wada.event.battlepass.PlayerGiftBattlePassEvent;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.network.ISocketClient;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerGiftBattlePassEventListener
        implements BukkitEventListener<PlayerGiftBattlePassEvent> {

    DonateService donateService;
    IAccountService accountService;
    GamePlayerService gamePlayerService;
    ISocketClient socketClient;

    @Override
    public void onEvent(PlayerGiftBattlePassEvent event) {
        var giver = event.getPlayer();
        var target = event.getTarget();
        var giverPlayer = GamePlayerUtil.getGamePlayer(giver);

        if (giver.getName().equals(target)) {
            MessageUtil.sendMessage(giverPlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_CAN_NOT_GIVE_YOURSELF);
            return;
        }

        accountService.getUuidByName(target).thenAccept(targetId -> {
            if (targetId == null) {
                MessageUtil.sendMessage(giverPlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_PLAYER_NOT_FOUND, target);
                return;
            }

            gamePlayerService.<User>getOfflinePlayer(targetId).toFuture().thenAccept(targetPlayer -> {
                if (targetPlayer == null) {
                    MessageUtil.sendMessage(giverPlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_PLAYER_NOT_FOUND, target);
                    return;
                }

                var battlePassData = targetPlayer.getBattlePassData();
                if (battlePassData.getTiers().contains(BattlePassConfiguration.DONATE_TIER)) {
                    MessageUtil.sendMessage(GamePlayerUtil.getGamePlayer(giver),
                            I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_ALREADY_HAS, target);
                    return;
                }

                donateService.buy(giver, "gift-donate-battle-pass", 1).thenAccept(invoiceResult -> {
                    if (invoiceResult != null && !invoiceResult.isSuccess()) return;

                    var onlineTarget = GamePlayerUtil.getGamePlayer(targetId);
                    if (onlineTarget != null) {
                        var onlineBattlePassData = onlineTarget.getBattlePassData();
                        onlineBattlePassData.getTiers().add(BattlePassConfiguration.DONATE_TIER);
                        MessageUtil.sendMessage(onlineTarget, Palette.GREEN_LIGHT, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_RECEIVE_BATTLE_PASS, giver.getDisplayName());
                    } else {
                        var e = new dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent(giver.getDisplayName(), targetId);
                        socketClient.writeAndAwaitResponse(BoosterService.NAMESPACE, e).thenAccept(response -> {
                            var result = (dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent) response;

                            MessageUtil.sendMessage(giverPlayer, Palette.GREEN_LIGHT,
                                    I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_YOU_GIFT_BATTLE_PASS, onlineTarget);

                            if (!result.isGiven()) {
                                gamePlayerService.<User>updatePlayer(targetId, gamePlayer ->
                                        gamePlayer.getBattlePassData().getTiers().add(BattlePassConfiguration.DONATE_TIER)).toFuture();
                            }
                        });
                    }
                });
            });
        });
    }

}
