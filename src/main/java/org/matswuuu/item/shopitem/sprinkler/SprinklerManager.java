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
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.user.Equipment;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;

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

        UserModTransfer.registerUserChannel("bss:place_sprinkler", (u, _) -> use(u));
    }

    public void use(User user) {
        val uuid = user.getUuid();
        val player = user.getPlayer();
        val sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);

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
            remove(sprinkler, list.getFirst(), user);

        Anime.killboardMessage(player, "beeswarm.sprinkler.success");

        val texture = Utils.getTexturedItemStack(sprinkler.getName());
        val entityLoc = block.getLocation().clone().subtract(0, 1, 0);
        val entity = (ArmorStand) fb.getWorld().spawnEntity(entityLoc, EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        val sprinklerUuid = UUID.randomUUID();
        new UserModTransfer()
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

    private void remove(Sprinkler sprinkler, SprinklerData sprinklerData, User user) {
        val uuid = user.getUuid();
        val sprinklers = active.get(sprinkler).get(uuid);

        sprinklerData.entity().remove();
        sprinklers.remove(sprinklerData);

        new UserModTransfer()
                .writeUUID(sprinklerData.uuid())
                .send("bss:remove_sprinkler", user);
    }

    public void removeAll(Sprinkler sprinkler, User user) {
        val map = active.get(sprinkler);
        val uuid = user.getUuid();
        if (!map.containsKey(uuid)) return;

        val list = new HashSet<>(map.get(uuid));
        for (val sprinklerData : list)
            remove(sprinkler, sprinklerData, user);

        map.remove(uuid);
    }

    @EventHandler
    public void onUserEquipsShopItem(UserEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Sprinkler sprinkler)) return;

        val user = event.getUser();

        removeAll(sprinkler, user);
        user.getEquipment().put(Equipment.SPRINKLER, sprinkler);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);
        if (sprinkler != null)
            removeAll(sprinkler, user);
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
            for (val list : active.get(sprinkler).values()) {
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
