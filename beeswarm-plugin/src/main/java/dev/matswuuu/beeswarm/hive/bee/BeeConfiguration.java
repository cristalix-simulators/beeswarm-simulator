package dev.matswuuu.beeswarm.hive.bee;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@ConfigurationProperties("hive")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeConfiguration {

    List<BeeType> beeTypes;

    @Bean
    public List<BeeType> beeTypes() {
        return beeTypes;
    }

}
