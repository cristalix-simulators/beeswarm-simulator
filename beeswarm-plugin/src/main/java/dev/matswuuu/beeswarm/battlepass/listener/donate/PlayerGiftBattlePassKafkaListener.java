package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent;
import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerGiftBattlePassKafkaListener {

    ISocketClient socketClient;

    @PostConstruct
    public void init() {
        socketClient.registerCapability(
                Capability.builder()
                        .className(PlayerGiftBattlePassEvent.class.getName())
                        .namespace(BoosterService.NAMESPACE)
                        .build()
        );
        socketClient.addListener(PlayerGiftBattlePassEvent.class, (_, payload) -> {
            var target = GamePlayerUtil.getGamePlayer(payload.getTarget());
            if (target != null) {
                var battlePassData = target.getBattlePassData();
                battlePassData.getTiers().add(BattlePassConfiguration.DONATE_TIER);
                MessageUtil.sendMessage(target, Palette.GREEN_LIGHT, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_RECEIVE_BATTLE_PASS, payload.getGiverName());
                payload.setGiven(true);
            }
        });
    }

}
