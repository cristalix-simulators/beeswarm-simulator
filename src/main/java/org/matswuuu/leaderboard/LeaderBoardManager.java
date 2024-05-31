package org.matswuuu.leaderboard;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.cristalix.paper.CristalixProtocol;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.user.database.MongoManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.world.WorldManager;
import reactor.core.publisher.Flux;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.IBoardModule;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Observable;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class LeaderBoardManager implements InitializableManager {

    IBoardModule boardModule = Wada.get().getBoardModule();
    WorldManager worldManager;
    MongoManager mongoManager;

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
    }

    private void createBoard(Location location, JsonObject jsonObject) {
        val board = boardModule.boardBuilder()
                .title(jsonObject.get("localizedName").getAsString())
                .addColumn("beeswarm.board.player", 200)
                .addColumn(jsonObject.get("column2").getAsString(), 50)
                .location(location)
                .build();

        val database = mongoManager.getMongoDatabase().getDatabase();
        Objects.requireNonNull(database, "Database is null");
        val collection = database.getCollection("BSS_data");
        Objects.requireNonNull(collection, "Collection is null");

        val resultPublisher = collection.find().sort(Sorts.descending("honey")).limit(500);
        Flux.from(resultPublisher).subscribe(map -> {
            for (val v : map.values()) {
                val document = (Document) v;
//                board.addContent()
            }
        });
    }

}
