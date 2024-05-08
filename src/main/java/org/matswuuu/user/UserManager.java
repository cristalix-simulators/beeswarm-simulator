package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.bear.Quest;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarm;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.mob.enemymob.fieldmob.FieldMobManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class UserManager implements InitializableManager {

    BeeSwarm beeSwarm;
    WorldsManager worldsManager;
    ItemManager itemManager;
    FieldMobManager fieldMobManager;
    BadgeManager badgeManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:loaded", (p, _) ->
                AdvancedModTransfer.removePlayerFromQueue(p));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();

        AdvancedModTransfer.addPlayerToQueue(player);

        val user = new User(player.getUniqueId());

        val bees = user.getBees();
        for (int i = 0; i < 25; i++)
            bees.put(i, null);

        user.getMobs().putAll(fieldMobManager.createMobs());
        badgeManager.createAllBadges(user);

        player.setBungeePlayer(user);
        //todo: remove later

        itemManager.getItemMap().values().forEach(v ->
                user.getItems().put(v, new Random().nextInt((10)) + 1));

        val service = IPermissionService.get();
        service.getPermissionContext(player.getUniqueId()).thenAccept(context ->
                Bukkit.getScheduler().runTask(beeSwarm, () ->
                        context.setPermissions(List.of("*"))));

        event.allow();
    }

    public void complete(User user, Quest.Requirement requirement, Map<String, Double> map) {
        badgeManager.completeBadges(user, requirement, map);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        val attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(100);
        player.setHealth(100);

        worldsManager.teleportToSpawn(player, "start");

        User user = player.getBungeePlayer();
        val items = user.getItems();
        val itemData = new AdvancedModTransfer();

        for (val e : items.entrySet()) {
            val item = e.getKey();
            if (item instanceof InventoryItem)
                itemData.writeString(item.getName())
                        .writeInt(item.getIndex())
                        .writeString(item.getLocalizedName())
                        .writeString(item.getDescription())
                        .writeString(item.getClass().getSimpleName())
                        .writeBoolean(item instanceof UsableItem)
                        .writeBoolean(item instanceof RepeatableUsableItem)
                        .writeInt(items.get(item));
        }

        itemData.send("bss:add_items", user);

        val stats = user.getStats();
        val statsData = new AdvancedModTransfer();
        for (val e : stats.entrySet()) {
            val s = e.getKey();
            statsData.writeInt(s.getIndex())
                    .writeString(s.getName())
                    .writeDouble(e.getValue());
        }

        statsData.send("bss:add_stats", user);
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        val player = event.getWhoClicked();
        event.setCancelled(player.getGameMode() != GameMode.CREATIVE);
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        val player = event.getPlayer();
        event.setCancelled(player.getGameMode() != GameMode.CREATIVE);
    }

    @RepeatingTask(period = 20)
    public class OverlayUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val player : Bukkit.getOnlinePlayers()) {
                User user = player.getBungeePlayer();

                new AdvancedModTransfer()
                        .writeString(Utils.formatNumber(user.getHoney()))
                        .send("bss:update_honey", player);

                val pollen = user.getPollen();
                val capacity = user.getCapacity();

                new AdvancedModTransfer()
                        .writeDouble(pollen / capacity)
                        .writeString(Utils.formatNumber(pollen))
                        .writeString(Utils.formatNumber(capacity))
                        .send("bss:update_pollen", player);
            }
        }

    }

}
