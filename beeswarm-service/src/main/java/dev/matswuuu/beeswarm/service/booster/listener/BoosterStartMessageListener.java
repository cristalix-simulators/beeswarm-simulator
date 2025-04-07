package dev.matswuuu.beeswarm.service.booster.listener;

import dev.matswuuu.beeswarm.service.booster.data.Booster;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jetbrains.annotations.NotNull;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class BoosterStartMessageListener {

    @KafkaListener(topics = "beeswarm-boosters", groupId = "${REALM_TYPE}-${REALM_ID}")
    public void onMessage(@NotNull ConsumerRecord<String, Booster> data) {
        var booster = data.value();
        System.out.println(booster + " " + booster.getClass());
    }

}
