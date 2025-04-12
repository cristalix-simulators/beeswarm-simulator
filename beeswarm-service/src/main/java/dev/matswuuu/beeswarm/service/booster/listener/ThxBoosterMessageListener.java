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

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ThxBoosterMessageListener {

    BoosterService boosterService;

//    @KafkaListener(
//            topics = BoosterConstants.BOOSTER_THX,
//            groupId = "${REALM_TYPE}-${REALM_ID}"
//    )
//    public void onMessage(@NotNull ConsumerRecord<String, UUID> data) {
//        var playerId = data.value();
//        boosterService.thxForBooster(playerId);
//    }

}
