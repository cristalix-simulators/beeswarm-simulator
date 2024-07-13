package org.matswuuu.leaderboard;

import com.google.gson.JsonObject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.IBoardModule;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LeaderBoardManager implements Listener {

    IPermissionService permissionService = IPermissionService.get();
    IBoardModule boardModule = Wada.get().getBoardModule();
    Set<LeaderBoardData> boards = new HashSet<>();
    BeeSwarmWorldService beeSwarmWorldService;

//    @NonFinal
//    MongoCollection<Document> collection;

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
