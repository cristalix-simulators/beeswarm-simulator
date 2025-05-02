package dev.matswuuu.beeswarm.booster.listener;

import dev.matswuuu.beeswarm.booster.event.BoosterEndEvent;
import dev.matswuuu.beeswarm.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.beeswarm.util.Topics;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterEndMessageListener {

    BoosterService boosterService;

    @KafkaListener(
            topics = Topics.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-end-group"
    )
    public void onMessage(BoosterEvent event) {
        if (event instanceof BoosterEndEvent endEvent) {
            boosterService.removeBooster(endEvent.getBooster());
        }
    }

}
