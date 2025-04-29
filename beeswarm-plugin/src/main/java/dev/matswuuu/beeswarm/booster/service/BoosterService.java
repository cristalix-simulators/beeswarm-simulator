package dev.matswuuu.beeswarm.booster.service;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.event.PlayerBuyBoosterEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.Topics;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterService {

    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;

    public void startBooster(Booster booster) {
        kafkaTemplate.send(Topics.BOOSTER, new PlayerBuyBoosterEvent(booster));
    }

}
