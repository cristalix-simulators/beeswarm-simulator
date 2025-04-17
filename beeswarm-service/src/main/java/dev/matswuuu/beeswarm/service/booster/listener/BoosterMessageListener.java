package dev.matswuuu.beeswarm.service.booster.listener;

import dev.matswuuu.beeswarm.service.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.service.booster.event.BoosterStopEvent;
import dev.matswuuu.beeswarm.service.booster.event.PlayerBuyBoosterEvent;
import dev.matswuuu.beeswarm.service.booster.event.PlayerThxBoosterEvent;
import dev.matswuuu.beeswarm.service.booster.service.BoosterService;
import dev.matswuuu.beeswarm.util.Topics;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterMessageListener {

    BoosterService boosterService;

    @SendTo
    @KafkaListener(
            topics = Topics.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-group"
    )
    public String onMessage(BoosterEvent event) {
        return switch (event) {
            case PlayerBuyBoosterEvent playerBuyBoosterEvent ->
                    boosterService.scheduleBooster(playerBuyBoosterEvent.getBooster());

            case PlayerThxBoosterEvent playerThxBoosterEvent ->
                    boosterService.thxForBooster(playerThxBoosterEvent.getPlayerId());

            case BoosterStopEvent boosterStopEvent ->
                    boosterService.stopBooster(boosterStopEvent.getBoosterName());

            default -> throw new IllegalArgumentException("Unhandled event type: " + event.getClass());
        };
    }

}
