package dev.matswuuu.beeswarm.leaderboard;

import dev.matswuuu.beeswarm.leaderboard.data.Leaderboard;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.Set;

@DependsOn({"stringToLocationConverter", "wada"})
@ConfigurationProperties("leaderboard")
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
