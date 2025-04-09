package dev.matswuuu.beeswarm.service;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class KafkaTest {

    KafkaTemplate<String, Object> kafkaTemplate;

    @Scheduled(fixedDelay = 10_000)
    public void sendMessage() {
        var booster = Booster.builder()
                .name("test")
                .build();
        kafkaTemplate.send("beeswarm-boosters", booster);
    }

}
