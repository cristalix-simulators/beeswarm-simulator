package dev.matswuuu.beeswarm.world;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties("game.world.beeswarm")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmWorldConfiguration  {

    List<BeeSwarmWorld> worlds;

    @Bean
    public Map<String, BeeSwarmWorld> beeSwarmWorlds() {
        return worlds.stream().collect(Collectors.toMap(
                BeeSwarmWorld::getName,
                w -> w,
                (_, v) -> v,
                LinkedHashMap::new)
        );
    }

}
