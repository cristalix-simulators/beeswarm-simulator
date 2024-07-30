package dev.matswuuu.beeswarm.item.craftable.usable.repeatable;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RepeatableUsableItemManager implements Listener {

    Map<UUID, AbstractItem> active = new HashMap<>();
    SchedulerService schedulerService;
    ItemService itemService;

    @PostConstruct
    public void init() {
        schedulerService.runTaskTimer(new RepeatableItemTask(active), 0, 20);
    }

    @MessageHandler("bss:repeatable_item")
    public void switchRepeatable(@Sender Player player, String itemName) {
        var uuid = player.getUniqueId();
        if (active.containsKey(uuid)) active.remove(uuid);
        else active.put(uuid, itemService.getItem(itemName));
    }

    @EventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        active.remove(event.getGamePlayer().getId());
    }

}
