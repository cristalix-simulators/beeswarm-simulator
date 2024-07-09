package org.matswuuu.leaderboard;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.world.BeeSwarmWorldService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.IBoardModule;

import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class LeaderBoardManager extends BukkitRunnable implements InitializableManager {

    IPermissionService permissionService = IPermissionService.get();
    IBoardModule boardModule = Wada.get().getBoardModule();
    Set<LeaderBoardData> boards = new HashSet<>();
    BeeSwarmWorldService beeSwarmWorldService;

//    @NonFinal
//    MongoCollection<Document> collection;

    @Override
    public void initialize() {
//        var jsonObject = GsonUtility.readJsonObject("structures/leaderboard.json");
////
////        for (var world : worldService.getWorlds()) {
////            var points = world.getMap().getBuildWorldState().getPoints().get("leaderboard");
////            if (points == null) continue;
////
////            for (var point : points) {
////                var location = worldService.getLocation(world.getWorld(), point);
////                var name = point.getTag();
////
////                createBoard(location, jsonObject.get(name).getAsJsonObject());
////            }
////        }
//
//        var mongoDatabase = mongoManager.getMongoDatabase();
//        var database = mongoDatabase.getDatabase();
//        Objects.requireNonNull(database, "Database is null");
//        collection = database.getCollection("BSS_data");
    }

    @Override
    public void run() {
//        for (var data : boards) {
//            var board = data.board();
//            var key = data.key();
//            board.clearContent();
//
//            var publisher = collection.find()
//                    .sort(Sorts.descending(key))
//                    .limit(500);
//            // todo: service.getPermissionContextList(listOfPlayersIds);
//            Flux.from(publisher)
//                    .collectList()
//                    .subscribe(result -> {
//                        var content = new HashMap<String, Double>();
//                        var futures = new ArrayList<CompletableFuture<Void>>();
//                        for (var document : result) {
//                            var uuid = UUID.fromString(document.get("id").toString());
//                            var amount = document.get(key);
//                            if (amount == null) continue;
//
//                            var future = permissionService.getPermissionContext(uuid).thenAccept(context ->
//                                    content.put(context.toDisplayName(), (double) amount));
//                            futures.add(future);
//                        }
//
//                        var array = futures.toArray(CompletableFuture[]::new);
//                        CompletableFuture.allOf(array).thenAccept(_ -> {
//                            content.entrySet().stream()
//                                    .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
//                                    .forEach(e -> board.addContent(e.getKey(), Utils.formatNumber(e.getValue())));
//
//                            board.updateContent();
//                            log.info("leaderboard '{}' updated", key);
//                        });
//                    });
//        }
    }

    private void createBoard(Location location, JsonObject jsonObject) {
//        var board = boardModule.boardBuilder()
//                .title(jsonObject.get("title").getAsString())
//                .addColumn("beeswarm.board.player", 35)
//                .addColumn(jsonObject.get("column2").getAsString(), 35)
//                .location(location)
//                .build();
//
//        var value = jsonObject.get("key").getAsString();
//        boards.add(new LeaderBoardData(board, value));
    }

}
