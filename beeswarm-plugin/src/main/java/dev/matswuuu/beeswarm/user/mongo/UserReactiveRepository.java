package dev.matswuuu.beeswarm.user.mongo;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerReactiveRepository;
import org.springframework.stereotype.Repository;

@Repository("gamePlayerReactiveRepositoryImpl")
public interface UserReactiveRepository extends GamePlayerReactiveRepository<User> {

    default Class<? extends GamePlayer> getGamePlayerClass() {
        return User.class;
    }

}
