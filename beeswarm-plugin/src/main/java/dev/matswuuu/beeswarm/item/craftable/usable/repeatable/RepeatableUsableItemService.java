package dev.matswuuu.beeswarm.item.craftable.usable.repeatable;

import dev.matswuuu.beeswarm.event.user.item.usable.RepeatableUsableItemActivateEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RepeatableUsableItemService extends BukkitRunnable implements Listener, MessageListener {

    Map<UUID, RepeatableUsableItem> active = new HashMap<>();
    ItemService itemService;

    @Override
    public void run() {
        var iterator = active.entrySet().iterator();

        while (iterator.hasNext()) {
            var e = iterator.next();
            var uuid = e.getKey();
            var item = e.getValue();
            var player = Bukkit.getPlayer(uuid);
            User user = player.getBungeePlayer();

            if (!user.getItems().containsKey((AbstractItem) item)) {
                iterator.remove();
                return;
            }

            new RepeatableUsableItemActivateEvent(user, item).callEvent();
        }
    }

    @MessageHandler(channel = "bss:repeatable_item")
    private void switchRepeatable(Player player, AdvancedModTransfer data) {
        var playerUuid = player.getUniqueId();
        if (active.containsKey(playerUuid)) {
            active.remove(playerUuid);
        } else {
            var itemName = data.readString();
            var item = (RepeatableUsableItem) itemService.getItem(itemName);

            active.put(playerUuid, item);
        }
    }

    @EventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        active.remove(user.getId());
    }

}
