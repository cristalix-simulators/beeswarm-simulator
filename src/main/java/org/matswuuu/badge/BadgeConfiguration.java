package org.matswuuu.badge;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.badge.data.Badge;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties("badge")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeConfiguration {

    List<Badge> badges;

    @Bean
    public List<Badge> badges() {
        return badges;
    }

}
