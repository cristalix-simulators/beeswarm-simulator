package dev.matswuuu.beeswarm.stat.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.Map;

@ConfigurationProperties("beeswarm.stat")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatConfiguration {

    Map<String, Float> defaultValues = Collections.emptyMap();
    Map<String, Float> maxValues = Collections.emptyMap();

}
