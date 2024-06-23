package org.matswuuu.world;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "world")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldConfiguration {

    List<WorldData> worlds;

    @Bean
    public List<WorldData> worlds() {
        return worlds;
    }

}
