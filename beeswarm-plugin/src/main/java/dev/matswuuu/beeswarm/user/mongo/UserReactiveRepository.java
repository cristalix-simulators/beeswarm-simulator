package dev.matswuuu.beeswarm.user.mongo;

import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerReactiveRepository;
import org.bson.Document;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.List;

@Repository
public interface UserReactiveRepository extends GamePlayerReactiveRepository<User> {

    default Class<? extends GamePlayer> getGamePlayerClass() {
        return User.class;
    }

    @Query(
            value = "{ 'leaderboardData.?0': { $exists: true }}",
            sort = "{ 'leaderboardData.?0': ?1 }"
    )
    Flux<Document> findAndSortByMapKey(LeaderboardKey key, int sortOrder);

}
