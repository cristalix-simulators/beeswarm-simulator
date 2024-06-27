package org.matswuuu.leaderboard;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mongodb.client.model.Sorts;
import com.mongodb.reactivestreams.client.MongoCollection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bson.Document;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.database.MongoManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.world.BeeSwarmWorldService;
import reactor.core.publisher.Flux;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.IBoardModule;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RepeatingTask(period = 20 * 60 * 60)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class LeaderBoardManager extends BukkitRunnable implements InitializableManager {

    IPermissionService permissionService = IPermissionService.get();
    IBoardModule boardModule = Wada.get().getBoardModule();
    Set<LeaderBoardData> boards = new HashSet<>();
    BeeSwarmWorldService beeSwarmWorldService;
    MongoManager mongoManager;

    @NonFinal
    MongoCollection<Document> collection;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("structures/leaderboard.json");
//
//        for (val world : worldService.getWorlds()) {
//            val points = world.getMap().getBuildWorldState().getPoints().get("leaderboard");
//            if (points == null) continue;
//
//            for (val point : points) {
//                val location = worldService.getLocation(world.getWorld(), point);
//                val name = point.getTag();
//
//                createBoard(location, jsonObject.get(name).getAsJsonObject());
//            }
//        }

        val mongoDatabase = mongoManager.getMongoDatabase();
        val database = mongoDatabase.getDatabase();
        Objects.requireNonNull(database, "Database is null");
        collection = database.getCollection("BSS_data");
    }

    @Override
    public void run() {
        for (val data : boards) {
            val board = data.board();
            val key = data.key();
            board.clearContent();

            val publisher = collection.find()
                    .sort(Sorts.descending(key))
                    .limit(500);
            // todo: service.getPermissionContextList(listOfPlayersIds);
            Flux.from(publisher)
                    .collectList()
                    .subscribe(result -> {
                        val content = new HashMap<String, Double>();
                        val futures = new ArrayList<CompletableFuture<Void>>();
                        for (val document : result) {
                            val uuid = UUID.fromString(document.get("id").toString());
                            val amount = document.get(key);
                            if (amount == null) continue;

                            val future = permissionService.getPermissionContext(uuid).thenAccept(context ->
                                    content.put(context.toDisplayName(), (double) amount));
                            futures.add(future);
                        }

                        val array = futures.toArray(CompletableFuture[]::new);
                        CompletableFuture.allOf(array).thenAccept(_ -> {
                            content.entrySet().stream()
                                    .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                                    .forEach(e -> board.addContent(e.getKey(), Utils.formatNumber(e.getValue())));

                            board.updateContent();
                            log.info("leaderboard '{}' updated", key);
                        });
                    });
        }
    }

    private void createBoard(Location location, JsonObject jsonObject) {
        val board = boardModule.boardBuilder()
                .title(jsonObject.get("title").getAsString())
                .addColumn("beeswarm.board.player", 35)
                .addColumn(jsonObject.get("column2").getAsString(), 35)
                .location(location)
                .build();

        val value = jsonObject.get("key").getAsString();
        boards.add(new LeaderBoardData(board, value));
    }

}
