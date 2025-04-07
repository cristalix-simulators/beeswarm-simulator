package dev.matswuuu.beeswarm.service;

import dev.matswuuu.beeswarm.service.booster.data.Booster;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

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
