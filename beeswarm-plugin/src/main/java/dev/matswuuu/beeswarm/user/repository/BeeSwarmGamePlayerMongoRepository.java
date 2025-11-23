package dev.matswuuu.beeswarm.user.repository;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.database.GamePlayerRepository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface BeeSwarmGamePlayerMongoRepository
        extends ReactiveMongoRepository<User, UUID>, GamePlayerRepository<User> {

}
