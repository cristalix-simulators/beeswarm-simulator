package dev.matswuuu.beeswarm.booster.service;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.kafka.core.KafkaTemplate;

public class BoosterService {

    KafkaTemplate<String, Object> kafkaTemplate;

    public void startBooster(User gamePlayer, Booster booster) {


        kafkaTemplate.send()
    }

}
