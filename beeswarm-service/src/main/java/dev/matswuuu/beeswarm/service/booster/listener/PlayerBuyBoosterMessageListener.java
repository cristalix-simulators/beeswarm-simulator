package dev.matswuuu.beeswarm.service.booster.listener;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.service.booster.event.PlayerBuyBoosterEvent;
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
public class PlayerBuyBoosterMessageListener {

    BoosterService boosterService;

//    @KafkaListener(
//            topics = BoosterConstants.BOOSTER_BUY,
//            groupId = "${REALM_TYPE}-${REALM_ID}"
//    )
//    public void onMessage(@NotNull ConsumerRecord<String, PlayerBuyBoosterEvent> data) {
//        var booster = data.value();
//        boosterService.scheduleBooster(booster);
//    }

}
