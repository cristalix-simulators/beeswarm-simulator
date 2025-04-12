package dev.matswuuu.beeswarm.service;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.service.booster.event.BoosterStopEvent;
import dev.matswuuu.beeswarm.service.booster.event.PlayerBuyBoosterEvent;
import dev.matswuuu.beeswarm.util.BoosterConstants;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.permissions.PermissionService;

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

        kafkaTemplate.send(BoosterConstants.BOOSTER, PlayerBuyBoosterEvent.builder().booster(booster).build());
        kafkaTemplate.send(BoosterConstants.BOOSTER, BoosterStopEvent.builder().build());
    }

}
