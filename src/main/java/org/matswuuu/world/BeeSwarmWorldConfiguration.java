package org.matswuuu.world;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "worlds")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmWorldConfiguration {

    List<BeeSwarmWorld> worlds;

    @Bean
    public List<BeeSwarmWorld> worlds() {
        return worlds;
    }

}
