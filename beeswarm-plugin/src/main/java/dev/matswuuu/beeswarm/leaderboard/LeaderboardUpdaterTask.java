package dev.matswuuu.beeswarm.leaderboard;

import dev.matswuuu.beeswarm.leaderboard.data.Leaderboard;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.configuration.database.mongo.MongoConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.*;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LeaderboardUpdaterTask {

    MongoConfiguration mongoConfiguration;
    ReactiveMongoTemplate reactiveMongoTemplate;
    Set<Leaderboard> leaderboards;
    IPermissionService permissionService;

    @Async
    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void update() {
        for (var leaderboard : leaderboards) {
            var board = leaderboard.getBoard();
            var keys = leaderboard.getKeys();
            board.clearContent();

            var mapKey = "leaderboardData." + leaderboard.getSortKey().name();
            var query = new Query()
                    .addCriteria(Criteria.where(mapKey).exists(true))
                    .with(Sort.by(Sort.Direction.DESC, mapKey))
                    .limit(100);

            reactiveMongoTemplate.find(query, Document.class, mongoConfiguration.getCollectionName())
                    .collectList()
                    .doOnError(e -> log.error("Error during updating leaderboard {}", leaderboard.getSortKey(), e))
                    .subscribe(documents -> {
                        var ids = documents.stream().map(d -> d.get("_id", UUID.class)).toList();
                        var documentMap = documents.stream()
                                .collect(Collectors.toMap(d -> d.get("_id", UUID.class), d -> d));

                        permissionService.getPermissionContextList(ids).thenAccept(contexts -> {
                            for (var context : contexts) {
                                var id = context.getId();
                                var document = documentMap.get(id);
                                var args = new String[keys.length];

                                for (int i = 0; i < keys.length; i++) {
                                    var key = keys[i];
                                    args[i] = key.equals("player") ?
                                            context.toDisplayName() :
                                            Utils.formatNumber(
                                                    document.get("leaderboardData", Document.class)
                                                            .get(key, Number.class).doubleValue()
                                            );
                                }

                                board.addContent(args);
                            }

                            board.updateContent();
                            log.info("leaderboard '{}' updated", board.getTitle());

                        }).exceptionally(e -> {
                            log.error(null, e);
                            return null;
                        });
                    });
        }
    }

}
