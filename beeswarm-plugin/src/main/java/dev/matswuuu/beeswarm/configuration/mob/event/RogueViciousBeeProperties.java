package dev.matswuuu.beeswarm.configuration.mob.event;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties("mob.event.rogueviciousbee")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class RogueViciousBeeProperties {

    List<String> fields;
    int rewardMin;
    int rewardMax;
    int giftedBonus;
    int basicHealth;
    int spikeAmount;

}
