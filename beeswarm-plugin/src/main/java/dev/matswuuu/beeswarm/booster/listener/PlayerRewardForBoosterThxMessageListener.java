package dev.matswuuu.beeswarm.booster.listener;

import dev.matswuuu.beeswarm.booster.BoosterService;
import dev.matswuuu.beeswarm.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.booster.event.BoosterStartEvent;
import dev.matswuuu.beeswarm.booster.event.PlayerRewardForBoosterThxEvent;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRewardForBoosterThxMessageListener {

    BoosterService boosterService;

    @KafkaListener(
            topics = Topics.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-thx-reward-group"
    )
    public void onMessage(BoosterEvent event) {
        if (!(event instanceof PlayerRewardForBoosterThxEvent rewardEvent)) return;

        var target = rewardEvent.getTarget();
        var gamePlayer = GamePlayerUtil.getGamePlayer(target);

        var boosters = rewardEvent.getBoosters();
        for (var booster : boosters) {
            boosterService.updateBooster(booster);
            if (gamePlayer != null) boosterService.thx(gamePlayer, booster.getBuyer());
            var buyer = GamePlayerUtil.getGamePlayer(booster.getBuyer());
            if (buyer != null) boosterService.thxBuyer(buyer, target);
        }
    }

}
