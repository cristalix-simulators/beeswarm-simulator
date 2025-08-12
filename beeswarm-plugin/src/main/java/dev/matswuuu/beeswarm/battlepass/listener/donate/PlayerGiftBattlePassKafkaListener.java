package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.battlepass.event.PlayerGiftBattlePassEvent;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import gg.cristalix.wada.color.palette.Palette;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

@Component
public class PlayerGiftBattlePassKafkaListener {

    @SendTo
    @KafkaListener(topics = Topics.BATTLE_PASS, groupId = "${REALM_TYPE}-${REALM_ID}-group")
    public Object onMessage(PlayerGiftBattlePassEvent event) {
        var target = GamePlayerUtil.getGamePlayer(event.getTarget());
        if (target != null) {
            var battlePassData = target.getBattlePassData();
            battlePassData.getTiers().add(BattlePassConfiguration.DONATE_TIER);
            MessageUtil.sendMessage(target, Palette.GREEN_LIGHT, I18N.BEESWARM_BATTLE_PASS_NOTIFICATION_RECEIVE_BATTLE_PASS, event.getGiverName());
            event.setGiven(true);
        }
        return event;
    }

}
