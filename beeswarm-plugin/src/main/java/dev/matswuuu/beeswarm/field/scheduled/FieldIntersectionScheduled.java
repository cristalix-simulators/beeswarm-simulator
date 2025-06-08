package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldIntersectionScheduled {

    GamePlayerService gamePlayerService;
    Map<String, Field> fields;

    @Scheduled(fixedRate = 50)
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var uuid = user.getId();
            var playerLocation = player.getLocation();

            for (var field : fields.values()) {
                var fieldPlayers = field.getPlayers();
                var isOnArea = field.getBoundingBox().contains(playerLocation);

                if (isOnArea && !fieldPlayers.contains(uuid)) {
                    new UserIntersectFieldEvent(user, field, true).callEvent();
                    fieldPlayers.add(uuid);
                } else if (!isOnArea && fieldPlayers.contains(uuid)) {
                    new UserIntersectFieldEvent(user, field, false).callEvent();
                    fieldPlayers.remove(uuid);
                }
            }
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();
        for (var field : fields.values()) {
            var intersected = field.getPlayers().remove(uuid);
            if (intersected) {
                new UserIntersectFieldEvent(user, field, false).callEvent();
            }
        }
    }

}
