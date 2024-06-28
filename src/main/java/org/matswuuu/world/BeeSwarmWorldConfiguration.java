package org.matswuuu.world;

import dev.matswuuu.world.GameWorld;
import dev.matswuuu.world.GameWorldConfiguration;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.Bee;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class BeeSwarmWorldConfiguration extends GameWorldConfiguration<BeeSwarmWorld> {

    @Bean
    public Map<String, BeeSwarmWorld> gameWorlds(Environment environment) {
        return super.gameWorlds();
    }

}
