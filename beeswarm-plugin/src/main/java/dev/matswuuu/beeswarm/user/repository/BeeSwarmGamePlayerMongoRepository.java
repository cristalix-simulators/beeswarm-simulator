package dev.matswuuu.beeswarm.user.repository;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.database.mongo.repository.GamePlayerMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BeeSwarmGamePlayerMongoRepository extends GamePlayerMongoRepository<User> {

}
