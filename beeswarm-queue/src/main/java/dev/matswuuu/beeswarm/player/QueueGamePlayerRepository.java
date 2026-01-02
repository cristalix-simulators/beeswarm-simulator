package dev.matswuuu.beeswarm.player;

import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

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
    public <S extends QueueGamePlayer> Mono<S> save(S gamePlayer) {
        return Mono.just(gamePlayer);
    }

    @Override
    public Mono<QueueGamePlayer> findById(UUID id) {
        return Mono.empty();
    }

}
