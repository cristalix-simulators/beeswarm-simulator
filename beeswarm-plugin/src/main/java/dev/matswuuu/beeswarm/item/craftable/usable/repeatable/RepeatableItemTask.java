package dev.matswuuu.beeswarm.item.craftable.usable.repeatable;

import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Scheduler(period = 60)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RepeatableItemTask implements Runnable {

    Map<UUID, AbstractItem> active;

    @Override
    public void run() {
        var iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var item = entry.getValue();
            var player = Bukkit.getPlayer(entry.getKey());
            User user = player.getBungeePlayer();

            if (!user.getItems().containsKey(item.getName())) {
                iterator.remove();
                return;
            }

            new RepeatableUsableItemActivateEvent<>(user, item, -1).callEvent();
        }
    }

}
