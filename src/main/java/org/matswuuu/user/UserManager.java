package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.EventListener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class UserManager implements Listener {
    BeeSwarm beeSwarm;
    ItemManager itemManager;

    public void addItem(User user, String itemName, int amount) {
        addItem(user, itemManager.getItem(itemName), amount);
    }

    public void addItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, amount, Integer::sum);
        new ModTransfer()
                .writeString(item.getName())
                .writeInt(items.get(item))
                .send("bss:update_item", user.getPlayer());
    }

    public void removeItem(User user, String itemName, int amount) {
        removeItem(user, itemManager.getItem(itemName), amount);
    }

    public void removeItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, -amount, Integer::sum);
        val itemAmount = items.get(item);
        if (itemAmount <= 0) {
            items.remove(item);
            new ModTransfer()
                    .writeString(item.getName())
                    .send("bss:remove_item", user.getPlayer());
        } else {
            new ModTransfer()
                    .writeString(item.getName())
                    .writeInt(itemAmount)
                    .send("bss:update_item", user.getPlayer());
        }
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();
        val user = new User(player.getUniqueId());

        player.setBungeePlayer(user);
        //todo: remove later

        user.setHoney(123_123_123_123_123L);
        itemManager.getItemMap().values().forEach(v ->
            user.getItems().put(v, new Random().nextInt((999))));

        val service = IPermissionService.get();
        service.getPermissionContext(player.getUniqueId()).thenAccept(context ->
                Bukkit.getScheduler().runTask(beeSwarm, () ->
                        context.setPermissions(List.of("*"))));

        event.allow();
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val items = user.getItems();
        val entries = items.entrySet();
        val outData = new ModTransfer();

        for (val e : entries) {
            val item = e.getKey();
            if (!(item instanceof ShopItem))
                outData.writeString(item.getName())
                        .writeInt(item.getIndex())
                        .writeString(item.getLocalizedName())
                        .writeString(item.getDescription())
                        .writeString(item.getClass().getSimpleName())
                        .writeInt(items.get(item));
        }

        outData.send("bss:add_items", player);
    }

    @RepeatingTask(period = 20)
    public class OverlayUpdater extends BukkitRunnable {
        @Override
        public void run() {
            val onlinePlayers = Bukkit.getOnlinePlayers();
            for (val player : onlinePlayers) {
                User user = player.getBungeePlayer();

                new ModTransfer()
                        .writeString(Utils.format(user.getHoney()))
                        .send("bss:update_honey", player);

                val pollen = user.getPollen();
                val capacity = user.getCapacity();

                new ModTransfer()
                        .writeDouble(pollen / capacity)
                        .writeString(Utils.format(pollen))
                        .writeString(Utils.format(capacity))
                        .send("bss:update_pollen", player);

                // todo: remove later
                StringBuilder stat = new StringBuilder();
                for (val entry : user.getStats().entrySet()) {
                    stat.append(entry.getKey().getName()).append(" §c").append(entry.getValue()).append("\n");
                }

                new ModTransfer()
                        .writeString(stat.toString())
                        .send("bss:update_stats", player);
            }
        }
    }
}
