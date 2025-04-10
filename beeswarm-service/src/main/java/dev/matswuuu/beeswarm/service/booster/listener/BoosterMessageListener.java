package dev.matswuuu.beeswarm.service.booster.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.service.booster.event.BoosterEvent;
import dev.matswuuu.beeswarm.service.booster.service.BoosterService;
import dev.matswuuu.beeswarm.util.BoosterConstants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.shaded.com.google.protobuf.DynamicMessage;
import org.jetbrains.annotations.NotNull;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterMessageListener {

    BoosterService boosterService;

    @KafkaListener(
            topics = BoosterConstants.BOOSTER,
            groupId = "${REALM_TYPE}-${REALM_ID}-group"
    )
    public void onMessage(BoosterEvent event) {
        System.out.println(event);
    }

}
