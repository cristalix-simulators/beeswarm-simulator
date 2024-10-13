package dev.matswuuu.beeswarm.leaderboard;

import com.mojang.authlib.properties.Property;
import dev.matswuuu.beeswarm.leaderboard.data.Leaderboard;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPreLoginEvent;
import org.bson.Document;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.permissions.*;
import ru.cristalix.core.tab.ITabService;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Scheduler(period = 20 * 60 * 60)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LeaderboardUpdaterTask implements Runnable {

    String collectionName;
    ReactiveMongoTemplate reactiveMongoTemplate;
    Set<Leaderboard> leaderboards;
    Set<UUID> localStaff;

    @Override
    public void run() {
        var permissionService = IPermissionService.get();
        for (var leaderboard : leaderboards) {
            var board = leaderboard.getBoard();
            var keys = leaderboard.getKeys();
            board.clearContent();

            var mapKey = "leaderboardData." + leaderboard.getSortKey().name();
            var query = new Query()
                    .addCriteria(Criteria.where(mapKey).exists(true))
                    .with(Sort.by(Sort.Direction.DESC, mapKey))
                    .limit(500);

            reactiveMongoTemplate.find(query, Document.class, collectionName)
                    .collectList()
                    .subscribe(documents -> {
                        var ids = documents.stream().map(d -> d.get("_id", UUID.class)).toList();
                        var documentMap = documents.stream()
                                .collect(Collectors.toMap(d -> d.get("_id", UUID.class), d -> d));

                        permissionService.getPermissionContextList(ids).thenAccept(contexts -> {
                            for (var context : contexts) {
                                var id = context.getId();
                                if (localStaff.contains(id)) {
                                    var permissionContext = (PermissionContext) context;
                                    permissionContext.getRoles().put(ConstantsBranch.STAFF_BRANCH, StaffGroups.LOCAL_STAFF);
                                    permissionContext.setDisplayGroup(context.getBestGroup()); // update best group
                                    permissionContext.setCustomProfile(new CustomProfile(StaffGroups.LOCAL_STAFF));

                                }

                                var document = documentMap.get(id);
                                var args = new String[keys.length];

                                for (int i = 0; i < keys.length; i++) {
                                    var key = keys[i];
                                    args[i] = key.equals("player") ?
                                            context.toDisplayName() :
                                            Utils.formatNumber(document.get("leaderboardData", Document.class).getLong(key));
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
