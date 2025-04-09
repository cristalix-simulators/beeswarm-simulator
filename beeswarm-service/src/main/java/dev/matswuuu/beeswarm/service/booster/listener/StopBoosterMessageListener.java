package dev.matswuuu.beeswarm.service.booster.listener;

import dev.matswuuu.beeswarm.service.booster.service.BoosterService;
import dev.matswuuu.beeswarm.util.BoosterConstants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jetbrains.annotations.NotNull;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StopBoosterMessageListener {

    BoosterService boosterService;

    @KafkaListener(
            topics = BoosterConstants.BOOSTER_STOP,
            groupId = "${REALM_TYPE}-${REALM_ID}"
    )
    public void onMessage(@NotNull ConsumerRecord<String, String> data) {
        var queueId = data.value();
        boosterService.stopBooster(queueId);
    }

}
