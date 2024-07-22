package dev.matswuuu.beeswarm.user.mongo;

import dev.matswuuu.beeswarm.user.data.User;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserDataRepository extends ReactiveMongoRepository<User, UUID> {

    @NotNull
    @Override
    <S extends User> Mono<S> save(@NotNull S entity);

    @NotNull
    @Override
    Mono<User> findById(@NotNull UUID uuid);

    @NotNull
    @Override
    Flux<User> findAll(@NotNull Sort sort);

}
