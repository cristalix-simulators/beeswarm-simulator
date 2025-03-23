package dev.matswuuu.beeswarm.bee.configuration;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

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
