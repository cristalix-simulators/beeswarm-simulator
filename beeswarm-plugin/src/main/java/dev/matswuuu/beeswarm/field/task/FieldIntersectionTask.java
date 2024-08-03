package dev.matswuuu.beeswarm.field.task;

import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Scheduler(period = 1)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldIntersectionTask implements Runnable {

    Set<UUID> intersected = new HashSet<>();
    GamePlayerService gamePlayerService;
    Map<String, Field> fields;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            var uuid = user.getId();
            var playerLocation = player.getLocation();

            for (var field : fields.values()) {
                var isOnArea = field.getBoundingBox().contains(playerLocation);
                var intersects = !intersected.contains(uuid);

                if (isOnArea && intersects) {
                    new UserIntersectFieldEvent(user, field, true).callEvent();
                    intersected.remove(uuid);
                } else if (!isOnArea && intersects) {
                    new UserIntersectFieldEvent(user, field, false).callEvent();
                    intersected.add(uuid);
                }
            }
        }
    }

}
