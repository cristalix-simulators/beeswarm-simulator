package dev.matswuuu.beeswarm.leaderboard;

import com.mongodb.client.model.Sorts;
import com.mongodb.internal.ExceptionUtils;
import com.mongodb.reactivestreams.client.MongoCollection;
import dev.matswuuu.beeswarm.leaderboard.data.Leaderboard;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserReactiveRepository;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.MongoCollectionUtils;
import org.springframework.data.mongodb.MongoDatabaseUtils;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.CriteriaDefinition;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import ru.cristalix.core.permissions.IPermissionService;

import javax.print.Doc;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Scheduler(period = 20 * 60 * 60)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LeaderboardUpdaterTask implements Runnable {

    ReactiveMongoTemplate reactiveMongoTemplate;
    Set<Leaderboard> leaderboards;

    @NonFinal
    MongoCollection<Document> collection;

    @PostConstruct
    public void init() {
        var collectionName = reactiveMongoTemplate.getCollectionName(User.class);
        reactiveMongoTemplate.getCollection(collectionName).subscribe(
                collection -> this.collection = collection
        );
    }

    @Override
    public void run() {
        var permissionService = IPermissionService.get();
        for (var leaderboard : leaderboards) {
            var board = leaderboard.getBoard();
            var keys = leaderboard.getKeys();
            board.clearContent();

            var publisher = collection.find()
                    .sort(Sorts.descending(leaderboard.getSortKey()))
                    .limit(500);
            Flux.from(publisher).collectList().subscribe(documents -> {
                var ids = documents.stream().map(d -> d.get("_id", UUID.class)).toList();
                var documentMap = documents.stream()
                        .collect(Collectors.toMap(d -> d.get("_id", UUID.class), d -> d));

                permissionService.getPermissionContextList(ids).thenAccept(contexts -> {
                    for (var context : contexts) {
                        var document = documentMap.get(context.getId());
                        var args = new String[keys.length];

                        for (int i = 0; i < keys.length; i++) {
                            var key = keys[i];
                            args[i] = key.equals("player") ?
                                    context.toDisplayName() : Utils.formatNumber(document.getDouble(key));
                        }

                         board.addContent(args);
                    }

                    board.updateContent();
                    log.info("leaderboard '{}' updated", board.getTitle());
                }).exceptionally(e -> {
                    throw new RuntimeException(e);
                });
            });
        }
    }

}
