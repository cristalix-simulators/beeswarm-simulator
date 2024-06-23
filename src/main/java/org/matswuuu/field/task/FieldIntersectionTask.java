package org.matswuuu.field.task;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.field.UserIntersectFieldEvent;
import org.matswuuu.field.Field;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RepeatingTask(period = 1)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FieldIntersectionTask extends BukkitRunnable {

    Set<UUID> intersected = new HashSet<>();
    UserRepository userRepository;
    List<Field> fields;

    @Override
    public void run() {
        for (var user : userRepository.getOnlineUsers()) {
            var player = user.getPlayer();
            var uuid = user.getUuid();
            var playerLocation = player.getLocation();

            for (var field : fields) {
                var isOnArea = field.getAabb().contains(playerLocation);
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
