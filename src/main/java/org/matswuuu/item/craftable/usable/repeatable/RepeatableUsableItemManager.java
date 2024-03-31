package org.matswuuu.item.craftable.usable.repeatable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RepeatableUsableItemManager implements Listener {
    Map<UUID, RepeatableUsableItem> active = new HashMap<>();
    ItemManager itemManager;

    @Inject
    public RepeatableUsableItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:repeatable_item", this::switchRepeatable);
    }

    private void switchRepeatable(Player player, ModTransfer data) {
        val pUuid = player.getUniqueId();
        if (active.containsKey(pUuid))
            active.remove(pUuid);
        else {
            val itemName = data.readString();
            val item = (RepeatableUsableItem) itemManager.getItem(itemName);

            active.put(pUuid, item);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val pUuid = player.getUniqueId();

        active.remove(pUuid);
    }

    @RepeatingTask(period = 20 * 3)
    public class RepeatableUsableItemEventExecutor extends BukkitRunnable {
        @Override
        public void run() {
            for (val e : new HashMap<>(active).entrySet()) {
                val uuid = e.getKey();
                val player = Bukkit.getPlayer(uuid);
                User user = player.getBungeePlayer();
                val item = e.getValue();

                if (!user.getItems().containsKey((AbstractItem) item)) {
                    active.remove(uuid);
                    return;
                }

                new RepeatableUsableItemActivatesEvent(player, item).callEvent();
            }
        }
    }
}
