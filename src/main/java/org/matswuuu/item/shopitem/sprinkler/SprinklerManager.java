package org.matswuuu.item.shopitem.sprinkler;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.events.item.PlayerEquipShopItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerManager implements Listener {
    BeeSwarm beeSwarm;
    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    Map<Sprinkler, Map<UUID, List<SprinklerData>>> active = new HashMap<>();

    @Inject
    public SprinklerManager(BeeSwarm beeSwarm, UserManager userManager,
                            ItemManager itemManager, FieldManager fieldManager) {
        this.beeSwarm = beeSwarm;
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;

        List<Sprinkler> sprinklers = itemManager.getItems(Sprinkler.class);
        for (val s : sprinklers)
            active.put(s, new HashMap<>());

        ModTransfer.registerChannel("bss:place_sprinkler", (p, data) -> use(p));
    }

    public void use(Player player) {
        User user = player.getBungeePlayer();
        val uuid = player.getUniqueId();
        val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);

        if (sprinkler == null) {
            Anime.killboardMessage(player, "beeswarm.sprinkler.nosprinkler");
            return;
        }

        val block = player.getLocation().getBlock();
        val fb = fieldManager.getFlowerBlock(block.getRelative(0, -1, 0));

        if (fb == null) {
            Anime.killboardMessage(player, "beeswarm.field.notification");
            return;
        }

        val sprinklers = active.get(sprinkler);
        sprinklers.computeIfAbsent(uuid, _ -> new ArrayList<>());
        val list = sprinklers.get(uuid);

        for (val data : list) {
            val loc1 = data.block().getLocation();
            val loc2 = block.getLocation();
            if (loc1.getWorld().equals(loc2.getWorld()) && loc1.distanceSquared(loc2) < 49) {
                Anime.killboardMessage(player, "beeswarm.sprinkler.tooclose");
                return;
            }
        }

        if (list.size() == sprinkler.getCount())
            remove(sprinkler, list.getFirst(), player);

        Anime.killboardMessage(player, "beeswarm.sprinkler.success");

        val texture = Utils.getTexturedItemStack(sprinkler.getName());
        val entityLoc = block.getLocation().clone().subtract(0, 1, 0);
        val entity = (ArmorStand) fb.getWorld().spawnEntity(entityLoc, EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        val sprinklerUuid = UUID.randomUUID();
        new ModTransfer()
                .writeUUID(sprinklerUuid)
                .writeString(fb.getWorld().getName())
                .writeInt(sprinkler.getRate())
                .writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .writeInt(sprinkler.getRadius())
                .send("bss:add_sprinkler", player);

        list.add(new SprinklerData(sprinklerUuid, block, entity));
    }

    private void remove(Sprinkler sprinkler, SprinklerData sprinklerData, Player player) {
        val uuid = player.getUniqueId();
        val sprinklers = active.get(sprinkler).get(uuid);

        sprinklerData.entity().remove();
        sprinklers.remove(sprinklerData);

        new ModTransfer()
                .writeUUID(sprinklerData.uuid())
                .send("bss:remove_sprinkler", player);
    }

    public void removeAll(Sprinkler sprinkler, Player player) {
        val map = active.get(sprinkler);
        val uuid = player.getUniqueId();
        if (!map.containsKey(uuid)) return;

        val list = new HashSet<>(map.get(uuid));
        for (val sprinklerData : list)
            remove(sprinkler, sprinklerData, player);

        map.remove(uuid);
    }

    @EventHandler
    public void onPlayerEquipShopItem(PlayerEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Sprinkler sprinkler)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        removeAll(sprinkler, player);
        user.getEquipment().put(User.Equipment.SPRINKLER, sprinkler);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
        if (sprinkler != null) removeAll(sprinkler, player);
    }

    @EventHandler
    public void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }

    @RepeatingTask(period = 20)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public class SprinklerExecutor extends BukkitRunnable {
        final SortedMap<Integer, Sprinkler> rateMap = new TreeMap<>();
        int tick = 1;

        public SprinklerExecutor() {
            for (val s : active.keySet())
                rateMap.put(s.getRate(), s);
        }

        @Override
        public void run() {
            for (val e : rateMap.entrySet()) {
                val k = e.getKey();
                val v = e.getValue();

                if (tick % k == 0) execute(v);
            }

            tick++;
            if (tick == rateMap.lastKey()) tick = 1;
        }

        private void execute(Sprinkler sprinkler) {
            val map = active.get(sprinkler).values();

            for (val list : map) {
                for (val sprinklerData : list) {
                    val radius = sprinkler.getRadius();
                    val mid = sprinklerData.block().getLocation().getBlock();
                    val loc1 = mid.getRelative(radius, -1, radius).getLocation();
                    val loc2 = mid.getRelative(-radius, -1, -radius).getLocation();

                    for (val l : Utils.getVolume(loc1, loc2)) {
                        val fb = fieldManager.getFlowerBlock(l.getBlock());
                        if (fb != null) fb.increase();
                    }
                }
            }
        }
    }
}
