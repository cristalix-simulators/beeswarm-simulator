package org.matswuuu.user.mongo;

import com.mongodb.MongoClientSettings;
import com.mongodb.client.model.Sorts;
import com.mongodb.reactivestreams.client.MongoCollection;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bson.Document;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserDataService {

    Map<UUID, User> users = new ConcurrentHashMap<>();
    ReactiveMongoTemplate template;
    MongoCollection<Document> playersCollection;

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public void removeUser(User user) {
        users.remove(user.getId());
    }

    public User getUser(UUID uuid) {
        return users.get(uuid);
    }

    public User getUser(Player player) {
        return getUser(player.getUniqueId());
    }

    public Collection<User> getOnlineUsers() {
        return users.values();
    }

    @CachePut(value = "users", key = "#uuid")
    @NotNull
    public CompletableFuture<User> findById(@NotNull UUID uuid) {
        var future = new CompletableFuture<User>();

        var query = new Query().addCriteria(Criteria.where("id").is(uuid));
        template.exists(query, User.class).subscribe(exists -> {
            if (exists) {
                template.find(new Query()
                                .addCriteria(Criteria.where("id").is(uuid))
                                .maxTime(Duration.ofSeconds(5)), User.class)
                        .subscribe(future::complete);
            } else {
                var user = new User(uuid);
                future.complete(user);
            }
        });

        return future;
    }

    @NotNull
    public CompletableFuture<List<Document>> findAll(@NotNull String sortKey, int limit) {
        var future = new CompletableFuture<List<Document>>();

        var publisher = playersCollection.find()
                .sort(Sorts.descending(sortKey))
                .limit(limit);
        Flux.from(publisher).collectList().subscribe(future::complete);

        return future;
    }

    @CachePut(value = "users", key = "#user.id")
    public void save(@NotNull User user) {
        template.save(user).subscribe();
    }

    public void save(@NotNull Player player) {
        save(getUser(player));
    }

    public void saveAll(@NotNull Collection<User> users) {
        for (var user : users)
            save(user);
    }

}
