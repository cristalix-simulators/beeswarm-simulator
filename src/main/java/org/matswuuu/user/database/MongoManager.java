package org.matswuuu.user.database;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.database.nosql.mongo.MongoDatabase;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MongoManager implements InitializableManager {

    final BeeSwarmPlugin beeSwarm;

    MongoDatabase mongoDatabase;
    PlayerDataService playerDataService;

    @Override
    public void initialize() {
        mongoDatabase = new MongoDatabase();
        connect();
        playerDataService = new PlayerDataService(mongoDatabase, "BSS");

        val connectionListener = new PlayerChangeConnectionStateListener(playerDataService);
        Bukkit.getServer().getPluginManager().registerEvents(connectionListener, beeSwarm);

        playerDataService.setCacheUpdateHandler(this::saveUser);

    }

    private void connect() {
        val properties = new Properties();

        try {
            val stream = BeeSwarmPlugin.class.getResourceAsStream("/config.properties");
            properties.load(stream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        val user = properties.getProperty("user");
        val password = properties.getProperty("password");
        val database = properties.getProperty("database");

        String connectionString = "mongodb://"
                + user + ":"
                + password + "@db2.hive.c7x.dev:27017,db3.hive.c7x.dev:27017/"
                + database + "?replicaSet=cri0";

        mongoDatabase.connect(connectionString).join();
    }

    private IDocument saveUser(UUID uuid) {
        User user = Bukkit.getPlayer(uuid).getBungeePlayer();
        val document = mongoDatabase.createDocument();

        GlobalSerializers.newJsonReader()
        document.put("honey", user.getHoney());

        return document;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();
        val document = playerDataService.requestCachedData(uuid);
        if (document != null) {
            val balance = document.getDouble("honey", 0d);

            System.out.println(balance);
        }
    }


}
