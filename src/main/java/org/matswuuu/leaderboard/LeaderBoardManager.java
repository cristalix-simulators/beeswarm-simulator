package org.matswuuu.leaderboard;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mongodb.client.model.Sorts;
import com.mongodb.reactivestreams.client.MongoCollection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.database.MongoManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.world.WorldManager;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.cristalix.core.database.FindOptions;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.database.nosql.mongo.MongoDocument;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.IBoardModule;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@Slf4j
@RepeatingTask(period = 20 * 60 * 60)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class LeaderBoardManager extends BukkitRunnable implements InitializableManager {

    IPermissionService permissionService = IPermissionService.get();
    IBoardModule boardModule = Wada.get().getBoardModule();
    Set<LeaderBoardData> boards = new HashSet<>();
    WorldManager worldManager;
    MongoManager mongoManager;

    @NonFinal
    MongoCollection<Document> collection;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("structures/leaderboard.json");

        for (val world : worldManager.getWorlds()) {
            val points = world.map().getBuildWorldState().getPoints().get("leaderboard");
            if (points == null) continue;

            for (val point : points) {
                val location = worldManager.getLocation(world.getWorld(), point);
                val name = point.getTag();

                createBoard(location, jsonObject.get(name).getAsJsonObject());
            }
        }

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

            Flux.from(publisher)
                    .sort(Comparator.comparing(o -> (double) o.get(key)))
                    .collectList()
                    .subscribe(result -> {
                        for (val document : result) {
                            val uuid = UUID.fromString(document.get("id").toString());
                            val a = document.get(key);
                            if (a == null) continue;
                            val amount = (double) a;
                            val value = Utils.formatNumber(amount);

                            permissionService.getPermissionContext(uuid).thenAccept(context ->
                                    board.addContent(context.toDisplayName(), value));
                        }

                        board.updateContent();
                        log.info("leaderboard '{}' updated", key);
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
