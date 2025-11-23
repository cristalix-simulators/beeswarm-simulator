package dev.matswuuu.beeswarm.user.configuration;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.repository.BeeSwarmGamePlayerMongoRepository;
import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.UUID;
import java.util.function.Function;

@Configuration
public class GamePlayerDataConfiguration {

    @Primary
    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return User::new;
    }

}
