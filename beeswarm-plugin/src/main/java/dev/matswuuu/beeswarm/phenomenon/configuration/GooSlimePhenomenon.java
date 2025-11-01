package dev.matswuuu.beeswarm.phenomenon.configuration;

import dev.matswuuu.beeswarm.util.number.IntRange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("beeswarm.phenomenon.goo-slime")
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class GooSlimePhenomenon extends Phenomenon {

    double fieldPercentage;
    IntRange perFieldAmountRange;
    IntRange sizeRange;
    Duration gooDuration;

}
