package dev.matswuuu.beeswarm.item.craftable.usable.repeatable;

import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RepeatableItemTask implements Runnable {

    Map<UUID, RepeatableUsableItem> active;

    @Override
    public void run() {
        var iterator = active.entrySet().iterator();

        while (iterator.hasNext()) {
            var e = iterator.next();
            var item = e.getValue();
            var player = Bukkit.getPlayer(e.getKey());
            User user = player.getBungeePlayer();

            if (!user.getItems().containsKey((AbstractItem) item)) {
                iterator.remove();
                return;
            }

            new RepeatableUsableItemActivateEvent(user, item, 1).callEvent();
        }
    }

}
