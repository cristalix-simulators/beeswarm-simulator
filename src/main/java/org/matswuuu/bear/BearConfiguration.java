package org.matswuuu.bear;

import org.matswuuu.bear.other.brown.BrownBear;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class BearConfiguration {

    @Bean
    public List<? extends AbstractBear> brownBear(List<? extends AbstractBear> bears) {
        return bears;
    }

}
