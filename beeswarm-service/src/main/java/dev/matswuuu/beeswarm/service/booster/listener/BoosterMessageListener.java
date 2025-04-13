package dev.matswuuu.beeswarm.service.booster.listener;

import dev.matswuuu.beeswarm.service.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.util.Topics;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

//@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterMessageListener {

    ApplicationEventPublisher eventPublisher;

    @KafkaListener(
            topics = Topics.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-group"
    )
    public void onMessage(BoosterEvent event) {
        eventPublisher.publishEvent(event);
    }

}
