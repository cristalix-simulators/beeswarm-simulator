package dev.matswuuu.beeswarm.world.configuration;

import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.stream.Collectors;

@ConfigurationProperties("beeswarm.world")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmWorldConfiguration  {

    List<BeeSwarmWorld> worlds;

    public SequencedMap<String, BeeSwarmWorld> getWorlds() {
        return worlds.stream().collect(Collectors.toMap(
                BeeSwarmWorld::getMapName,
                w -> w,
                (_, v) -> v,
                LinkedHashMap::new)
        );
    }

}
