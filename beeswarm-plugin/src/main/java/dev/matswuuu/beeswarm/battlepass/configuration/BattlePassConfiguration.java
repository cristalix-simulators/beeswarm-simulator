package dev.matswuuu.beeswarm.battlepass.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Set;

@ConfigurationProperties("beeswarm.battle-pass")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassConfiguration {

    Set<BattlePassMissionProperties> missions;

}
