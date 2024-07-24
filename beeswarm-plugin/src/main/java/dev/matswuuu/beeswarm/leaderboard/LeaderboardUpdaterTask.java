package dev.matswuuu.beeswarm.leaderboard;

import dev.matswuuu.beeswarm.leaderboard.data.Leaderboard;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Scheduler(period = 20 * 60 * 60)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LeaderboardUpdaterTask implements Runnable {

    UserDataService userDataService;
    Set<Leaderboard> leaderboards;

    @Override
    public void run() {
        var permissionService = IPermissionService.get();
        for (var leaderboard : leaderboards) {
            var board = leaderboard.getBoard();
            var keys = leaderboard.getKeys();
            board.clearContent();

            userDataService.findAll(500, keys).thenAccept(documents -> {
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
                                    context.toDisplayName() : Utils.formatNumber(document.getLong(key));
                        }

                        board.addContent(args);
                    }

                    log.info("leaderboard '{}' updated", board.getTitle());
                });
            });
        }
    }

}
