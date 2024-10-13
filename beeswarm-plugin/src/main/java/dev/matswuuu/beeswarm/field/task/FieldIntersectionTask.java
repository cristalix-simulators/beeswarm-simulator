package dev.matswuuu.beeswarm.field.task;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerDataListener;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Scheduler(period = 1)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldIntersectionTask implements Runnable, Listener {

    Map<Field, Set<UUID>> intersected = new HashMap<>();
    GamePlayerService gamePlayerService;
    Map<String, Field> fields;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var uuid = user.getId();
            var playerLocation = player.getLocation();

            for (var field : fields.values()) {
                intersected.putIfAbsent(field, new HashSet<>());
                var set = intersected.get(field);
                var isOnArea = field.getBoundingBox().contains(playerLocation);

                if (isOnArea && !set.contains(uuid)) {
                    new UserIntersectFieldEvent(user, field, true).callEvent();
                    set.add(uuid);
                } else if (!isOnArea && set.contains(uuid)) {
                    new UserIntersectFieldEvent(user, field, false).callEvent();
                    set.remove(uuid);
                }
            }
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();
        for (var e : intersected.entrySet()) {
            if (e.getValue().remove(uuid))
                new UserIntersectFieldEvent(user, e.getKey(), false).callEvent();
        }
    }

}
