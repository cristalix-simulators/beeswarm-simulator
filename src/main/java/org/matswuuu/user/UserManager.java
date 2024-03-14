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
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@EventListener
@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class UserManager implements Listener {
    BeeSwarm beeSwarm;
    ItemManager itemManager;
    Map<UUID, User> users = new HashMap<>();

    @Inject
    public UserManager(BeeSwarm beeSwarm, ItemManager itemManager) {
        this.beeSwarm = beeSwarm;
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:inventory_press", this::openInventory);

        new OverlayUpdater().runTaskTimer(beeSwarm, 0, 20);
    }

    public User createUser(Player player) {
        val uuid = player.getUniqueId();
        val user = new User(uuid);

        users.put(uuid, user);
        return user;
    }

    public User getUser(Player player) {
        return users.get(player.getUniqueId());
    }

    public void openInventory(Player player, ModTransfer data) {
        val user = getUser(player);

        val items = user.getItems();
        val sortedItems = itemManager.sortItems(items.keySet());


        val outData = new ModTransfer();

        for (val item : sortedItems) {
            val channel = item instanceof UsableItem ? ((UsableItem) item).getChannel() : "";

            if (!(item instanceof ShopItem))
                outData.writeString(item.getName())
                        .writeString(item.getLocalizedName())
                        .writeString(Utils.format(items.get(item)))
                        .writeString(item.getDescription())
                        .writeString(channel);
        }

        outData.send("bss:inventory_open", player);
    }

    public void addPollen(Player player, FlowerBlock fb, double collected) {
        Stats pMultiplier;
//        Stats pInstant = switch (fb.getColor()) {
//            case RED -> {
//                pMultiplier = Stats.RED_POLLEN;
//                yield Stats.INSTANT_RED_CONVERSION;
//            }
//            case BLUE -> {
//                pMultiplier = Stats.BLUE_POLLEN;
//                yield Stats.INSTANT_BLUE_CONVERSION;
//            }
//            case WHITE -> {
//                pMultiplier = Stats.WHITE_POLLEN;
//                yield Stats.INSTANT_WHITE_CONVERSION;
//            }
//        };
//
//        val pollen = user.getPollen();
//        var honey = user.getHoney();
//        val capacity = user.getCapacity();
//        val stats = user.getStats();
//
//        var all = (collected + fb.getValue() * stats.get(pMultiplier)) * stats.get(Stats.POLLEN);
//
//        all += all * fb.getBoostPercent();
//        if (fb.getGoo() != 0) honey += all * 0.4;
//
//        if (pollen + all > capacity) {
//            user.setCapacity(pollen);
//            Anime.killboardMessage(user.getPlayer(), "§cРюкзак полный!");
//            return;
//        }
//
//        var h = all * stats.get(pInstant);
//        honey += h;
//
//        all -= h;
//        h = all * stats.get(Stats.INSTANT_CONVERSION);
//
//        user.setHoney(honey + h);
//        user.setPollen(pollen + all - h);
    }

    public void addItem(Player player, AbstractItem item, int amount) {
        addItem(getUser(player), item, amount);
    }
    public void addItem(User user, String itemName, int amount) {
        addItem(user, itemManager.getItem(itemName), amount);
    }

    public void addItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, amount, Integer::sum);
    }

    public void removeItem(Player player, AbstractItem item, int amount) {
        removeItem(getUser(player), item, amount);
    }

    public void removeItem(User user, String itemName, int amount) {
        removeItem(user, itemManager.getItem(itemName), amount);
    }

    public void removeItem(User user, AbstractItem item, int amount) {
        val items = user.getItems();

        items.merge(item, -amount, Integer::sum);
        if (items.get(item) <= 0) items.remove(item);
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();

        val user = createUser(player);


        //todo: remove later
        user.setHoney(123_123_123_123_123L);
        itemManager.getItems().values().forEach(v ->
                user.getItems().put(v, new Random().nextInt(999)));

        val service = IPermissionService.get();
        service.getPermissionContext(player.getUniqueId()).thenAccept(context ->
                Bukkit.getScheduler().runTask(beeSwarm, () ->
                        context.setPermissions(List.of("*"))));



        event.allow();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();

        users.remove(uuid);

        //  val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
        //  if (sprinkler != null) sprinkler.removeAll(user);
    }

    public class OverlayUpdater extends BukkitRunnable {
        @Override
        public void run() {
            val values = users.values();
            for (val u : values) {
                val player = u.getPlayer();

                new ModTransfer()
                        .writeString(Utils.format(u.getHoney()))
                        .send("bss:update_honey", player);

                new ModTransfer()
                        .writeDouble(u.getPollen() / u.getCapacity())
                        .writeString(Utils.format(u.getPollen()))
                        .writeString(Utils.format(u.getCapacity()))
                        .send("bss:update_pollen", player);

                // todo: remove later
                StringBuilder stat = new StringBuilder();
                for (val entry : u.getStats().entrySet()) {
                    stat.append(entry.getKey().getName()).append(" §c").append(entry.getValue()).append("\n");
                }

                new ModTransfer()
                        .writeString(stat.toString())
                        .send("bss:update_stats", player);
            }
        }
    }
}
