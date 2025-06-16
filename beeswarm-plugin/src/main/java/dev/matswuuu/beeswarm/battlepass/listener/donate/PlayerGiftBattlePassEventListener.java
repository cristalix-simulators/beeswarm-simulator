package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.wada.event.battlepass.PlayerGiftBattlePassEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.bukkit.entity.Player;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerGiftBattlePassEventListener
        implements BukkitEventListener<PlayerGiftBattlePassEvent> {

    DonateService donateService;
    IAccountService accountService;
    GamePlayerService gamePlayerService;
    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;

    @Async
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

            var targetPlayer = gamePlayerService.<User>getOfflinePlayer(targetId).orElse(null);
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

                var e = new dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent(giver.getDisplayName(), targetId);
                var record = new ProducerRecord<String, Object>(Topics.BATTLE_PASS, e);
                kafkaTemplate.sendAndReceive(record).thenAccept(response -> {
                    var result = (dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent) response.value();

                    MessageUtil.sendMessage(giverPlayer, Color.LIGHT_GREEN,
                            I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_YOU_GIFT_BATTLE_PASS, target);

                    if (!result.isGiven()) {
                        gamePlayerService.<User>updatePlayer(targetId, gamePlayer ->
                                gamePlayer.getBattlePassData().getTiers().add(BattlePassConfiguration.DONATE_TIER));
                    }
                });
            });
        });

//        Mono.fromFuture(accountService.getUuidByName(target))
//                .switchIfEmpty(Mono.fromRunnable(() ->
//                        MessageUtil.sendMessage(giverPlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_PLAYER_NOT_FOUND, target))
//                )
//                .flatMap(targetId ->
//                        gamePlayerService.<User>getOfflinePlayer(targetId)
//                                .switchIfEmpty(Mono.fromRunnable(() ->
//                                        MessageUtil.sendMessage(giverPlayer, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_PLAYER_NOT_FOUND, target))
//                                )
//                                .flatMap(targetPlayer -> {
//                                    var battlePassData = targetPlayer.getBattlePassData();
//                                    if (battlePassData.getTiers().contains(BattlePassConfiguration.DONATE_TIER)) {
//                                        MessageUtil.sendMessage(GamePlayerUtil.getGamePlayer(giver),
//                                                I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_ALREADY_HAS, target);
//                                        return Mono.empty();
//                                    }
//
//                                    return Mono.fromFuture(donateService.buy(giver, "gift-donate-battle-pass", 1))
//                                            .filter(invoiceResult -> invoiceResult == null || invoiceResult.isSuccess())
//                                            .flatMap(_ -> {
//                                                var e = new dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent(giver.getDisplayName(), targetId);
//                                                return Mono.fromFuture(kafkaTemplate.sendAndReceive(new ProducerRecord<>(Topics.BATTLE_PASS, e)))
//                                                        .flatMap(record -> {
//                                                            var result = (dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent) record.value();
//
//                                                            MessageUtil.sendMessage(giverPlayer, Color.LIGHT_GREEN,
//                                                                    I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_YOU_GIFT_BATTLE_PASS, target);
//
//                                                            if (result.isGiven()) {
//                                                                return Mono.empty();
//                                                            } else {
//                                                                return gamePlayerService.<User>updatePlayer(targetId, gamePlayer ->
//                                                                        gamePlayer.getBattlePassData().getTiers().add(BattlePassConfiguration.DONATE_TIER));
//                                                            }
//                                                        });
//                                            });
//                                }))
//                .subscribe();
    }

}
