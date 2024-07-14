package org.matswuuu.leaderboard;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.leaderboard.data.Leaderboard;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties("leadeboard")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LeaderboardConfiguration {

    Set<Leaderboard> boards;

    @Bean
    public Set<Leaderboard> leaderboards() {
        return boards;
    }

}
