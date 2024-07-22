package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.badge.data.Badge;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties("badge")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeConfiguration {

    List<Badge> badges;

    @Bean
    public Map<String, Badge> badges() {
        return badges.stream().collect(Collectors.toMap(Badge::getName, v -> v));
    }

}
