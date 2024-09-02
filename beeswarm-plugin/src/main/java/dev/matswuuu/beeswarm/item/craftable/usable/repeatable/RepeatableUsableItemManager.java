package dev.matswuuu.beeswarm.item.craftable.usable.repeatable;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
public class RepeatableUsableItemManager {

    Map<UUID, AbstractItem> active = new HashMap<>();
    SchedulerService schedulerService;

    @PostConstruct
    public void init() {
        schedulerService.runTaskTimer(new RepeatableItemTask(active), 0, 20);
    }

    @MessageHandler(ModTransferChannel.SWITCH_REPEATABLE_ITEM_STATE)
    public void switchRepeatable(@Sender User user, String itemName) {
        var uuid = user.getId();
        if (active.containsKey(uuid)) active.remove(uuid);
        else active.put(uuid, user.getItems().get(itemName));
    }

    @GenericEventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        active.remove(event.getGamePlayer().getId());
    }

}
