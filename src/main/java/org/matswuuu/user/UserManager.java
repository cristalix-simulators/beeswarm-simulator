package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class UserManager implements Listener {
    BeeSwarm beeSwarm;
    WorldsManager worldsManager;
    ItemManager itemManager;
    EnemyMobManager mobManager;

    @Inject
    public UserManager(BeeSwarm beeSwarm, WorldsManager worldsManager,
                       ItemManager itemManager, EnemyMobManager mobManager) {
        this.beeSwarm = beeSwarm;
        this.worldsManager = worldsManager;
        this.itemManager = itemManager;
        this.mobManager = mobManager;

        ModTransfer.registerChannel("bss:defeat_mob", this::defeatMob);
    }

    private void defeatMob(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val uuid = data.readUUID();
        val mob = user.getMobs().get(uuid);

        user.addBattlePoints(mob.getBattlePointsReward());
        user.changeHoneyAmount(mob.getHoneyReward());
        val entries = mob.getItemReward().entrySet();
        for (val e : entries)
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());
    }

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();
        val user = new User(player.getUniqueId());
        val mobs = user.getMobs();
        for (val mob : mobManager.createMobs())
           mobs.put(UUID.randomUUID(), mob);

        player.setBungeePlayer(user);
        //todo: remove later

        itemManager.getItemMap().values().forEach(v ->
            user.getItems().put(v, new Random().nextInt((999))));

        val service = IPermissionService.get();
        service.getPermissionContext(player.getUniqueId()).thenAccept(context ->
                Bukkit.getScheduler().runTask(beeSwarm, () ->
                        context.setPermissions(List.of("*"))));

        event.allow();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        val world = worldsManager.getWorld("start").getWorld();

        worldsManager.teleportToSpawn(player, world);
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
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
            if (!(item instanceof ShopItem) && !(item instanceof Amulet))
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
