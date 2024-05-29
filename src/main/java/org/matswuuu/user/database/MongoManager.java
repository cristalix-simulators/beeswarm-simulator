package org.matswuuu.user.database;

import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mongodb.MongoCommandException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.checkerframework.checker.units.qual.N;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;
import ru.cristalix.core.data.exception.MaxAttemptsReachedException;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.database.nosql.mongo.MongoDatabase;

import java.io.IOException;
import java.time.Duration;
import java.util.Iterator;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MongoManager implements InitializableManager {

    UserManager userManager;

    @NonFinal
    MongoDatabase mongoDatabase;
    @NonFinal
    PlayerDataService playerDataService;

    @Override
    public void initialize() {
        mongoDatabase = new MongoDatabase();
        connect();
        playerDataService = new PlayerDataService(mongoDatabase, "BSS");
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
        val player = Bukkit.getPlayer(uuid);
        if (player == null) return null;

        User user = player.getBungeePlayer();
        return mongoDatabase.createDocument().fromObject(user);
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();
        playerDataService.requestData(player).thenAccept((document) -> {
            AdvancedModTransfer.addPlayerToQueue(player);

            val uuid = player.getUniqueId();
//            val document = playerDataService.requestCachedData(uuid);

//            val user = document == null ?
//                    userManager.createUser(uuid) : document.toObject(User.class);
//            val user = document.toObject(User.class);
            System.out.println(document.toJson());
            player.setBungeePlayer(new User(uuid));

            event.allow();
        }).exceptionally((e) -> {
            log.warn(e.getMessage(), e);
            event.disconnect("Не удалось получить ваши данные, попробуйте зайти снова.");
            return null;
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer().getUniqueId();
        val cacheUpdateHandler = this.playerDataService.getCacheUpdateHandler();
        if (cacheUpdateHandler != null) {
            val document = cacheUpdateHandler.apply(player);
            if (document != null) this.playerDataService.updateCachedData(player, document);
        }

        playerDataService.updateData(player, false).exceptionally((e) -> {
            log.warn(e.getMessage(), e);
            return null;
        });
    }

}
