package dev.matswuuu.beeswarm.configuration.mob.event;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.List;

@ConfigurationProperties("mob.event.rogueviciousbee")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class RogueViciousBeeProperties {

    Collection<String> fields;
    int rewardMin;
    int rewardMax;
    int giftedBonus;
    int basicHealth;
    int spikeAmount;

}
