package dev.matswuuu.beeswarm.player;

import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
public class QueueGamePlayerRepository implements GamePlayerRepository<QueueGamePlayer> {

    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return QueueGamePlayer::new;
    }

    @Override
    public Optional<QueueGamePlayer> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public <S extends QueueGamePlayer> S save(S entity) {
        return entity;
    }

}
