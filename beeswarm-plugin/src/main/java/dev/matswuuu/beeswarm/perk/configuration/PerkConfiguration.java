package dev.matswuuu.beeswarm.perk.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("beeswarm.perk")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PerkConfiguration {

    Set<PerkProperties> perks;

}
