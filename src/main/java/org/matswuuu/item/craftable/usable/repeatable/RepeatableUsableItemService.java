package org.matswuuu.item.craftable.usable.repeatable;

import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.event.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RepeatingTask(period = 20 * 3)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class RepeatableUsableItemService extends BukkitRunnable implements Listener, MessageListener {

    Map<UUID, RepeatableUsableItem> active = new HashMap<>();
    ItemService itemService;

    @Override
    public void run() {
        val iterator = active.entrySet().iterator();

        while (iterator.hasNext()) {
            val e = iterator.next();
            val uuid = e.getKey();
            val item = e.getValue();
            val player = Bukkit.getPlayer(uuid);
            User user = player.getBungeePlayer();

            if (!user.getItems().containsKey((AbstractItem) item)) {
                iterator.remove();
                return;
            }

            new RepeatableUsableItemActivatesEvent(user, item).callEvent();
        }
    }

    @MessageHandler(channel = "bss:repeatable_item")
    private void switchRepeatable(Player player, AdvancedModTransfer data) {
        val playerUuid = player.getUniqueId();
        if (active.containsKey(playerUuid)) {
            active.remove(playerUuid);
        } else {
            val itemName = data.readString();
            val item = (RepeatableUsableItem) itemService.getItem(itemName);

            active.put(playerUuid, item);
        }
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getId();

        active.remove(uuid);
    }

}
