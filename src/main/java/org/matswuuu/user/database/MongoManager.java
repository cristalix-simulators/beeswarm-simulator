package org.matswuuu.user.database;

import com.google.gson.GsonBuilder;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.netty.util.internal.logging.Slf4JLogger;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.database.nosql.mongo.MongoDatabase;
import ru.cristalix.core.i18n.I18n;

import java.io.IOException;
import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MongoManager implements InitializableManager {

    UserSerializerManager userSerializerManager;

    @NonFinal
    MongoDatabase mongoDatabase;
    @NonFinal
    PlayerDataService playerDataService;

    @Override
    public void initialize() {
        mongoDatabase = new MongoDatabase();
        connect();
        mongoDatabase.deleteCollection("BSS_data");
        playerDataService = new PlayerDataService(mongoDatabase, "BSS");
    }

    private void connect() {
        val properties = new Properties();

        try {
            val stream = BeeSwarmPlugin.class.getResourceAsStream("/config.properties");
            properties.load(stream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        val link = properties.getProperty("link")
                .replace("%USER%", properties.getProperty("user"))
                .replace("%PASSWORD%", properties.getProperty("password"))
                .replace("%DATABASE%", properties.getProperty("database"));

        mongoDatabase.connect(link).join();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();
        AdvancedModTransfer.addPlayerToQueue(player);

        playerDataService.requestData(player).thenAccept((_) -> {
            AdvancedModTransfer.changeDataState(player);
            event.allow();
        }).exceptionally((e) -> {
            log.warn(e.getMessage(), e);
            event.disconnect(I18n.of("beeswarm.data.notloaded"));
            return null;
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();
        val document = playerDataService.requestCachedData(uuid);

        val user = document == null || document.keys().size() == 2 ?
                userSerializerManager.createUser(uuid) : document.toObject(User.class);
        player.setBungeePlayer(user);

        new UserJoinEvent(user).callEvent();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        if (user != null) new UserQuitEvent(user).callEvent();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();
        val document = mongoDatabase.createDocument().fromObject(user);

        playerDataService.updateCachedData(uuid, document);
        playerDataService.updateData(uuid, false).exceptionally((e) -> {
            log.warn(e.getMessage(), e);
            return null;
        });
    }

}
