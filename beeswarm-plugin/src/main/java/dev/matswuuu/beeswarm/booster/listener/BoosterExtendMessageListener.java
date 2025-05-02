package dev.matswuuu.beeswarm.booster.listener;

import dev.matswuuu.beeswarm.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.booster.event.BoosterExtendEvent;
import dev.matswuuu.beeswarm.booster.event.BoosterStartEvent;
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
public class BoosterExtendMessageListener {

    BoosterService boosterService;

    @KafkaListener(
            topics = Topics.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-extend-group"
    )
    public void onMessage(BoosterEvent event) {
        if (event instanceof BoosterExtendEvent extendEvent) {
            boosterService.extendBooster(extendEvent.getBooster());
        }
    }

}
