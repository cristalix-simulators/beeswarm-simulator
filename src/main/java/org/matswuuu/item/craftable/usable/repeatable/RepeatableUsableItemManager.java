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
import org.matswuuu.event.item.RepeatableUsableItemActivatesEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;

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

        UserModTransfer.registerPlayerChannel("bss:repeatable_item", this::switchRepeatable);
    }

    private void switchRepeatable(Player player, UserModTransfer data) {
        val playerUuid = player.getUniqueId();
        if (active.containsKey(playerUuid))
            active.remove(playerUuid);
        else {
            val itemName = data.readString();
            val item = (RepeatableUsableItem) itemManager.getItem(itemName);

            active.put(playerUuid, item);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val playerUuid = player.getUniqueId();

        active.remove(playerUuid);
    }

    @RepeatingTask(period = 20 * 3)
    public class RepeatableUsableItemEventExecutor extends BukkitRunnable {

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

    }

}
