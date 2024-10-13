package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties("mob.event.rogueviciousbee")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RogueViciousBeeConfiguration {

    List<String> fields;
    int rewardMin;
    int rewardMax;
    int giftedBonus;
    int basicHealth;
    int spikeAmount;

}
