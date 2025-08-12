package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.configuraiton;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Set;

@ConfigurationProperties("beeswarm.mob.rogue-vicious-bee")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeConfiguration {

    Set<String> spawnFields;
    RogueViciousBeeProperties entity;
    int spikeDamage;
    int spikeAmount;
    Duration spikeAppearDelay;
    Duration spikeLifetime;

}
