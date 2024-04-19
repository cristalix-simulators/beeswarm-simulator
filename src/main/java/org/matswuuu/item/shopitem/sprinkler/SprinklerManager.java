package org.matswuuu.item.shopitem.sprinkler;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.events.player.PlayerBeeSwarmLoadedEvent;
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
    Map<Sprinkler, Map<UUID, SprinklerData>> active = new HashMap<>();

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
        sprinklers.computeIfAbsent(uuid, k -> new SprinklerData());
        val sprinklerData = sprinklers.get(uuid);

        val map = sprinklerData.getBlocks();
        val blocks = map.keySet();
        for (val b : blocks) {
            if (b.getLocation().distanceSquared(block.getLocation()) < 49) {
                Anime.killboardMessage(player, "beeswarm.sprinkler.tooclose");
                return;
            }
        }

        if (blocks.size() == sprinkler.getCount())
            remove(sprinkler, blocks.getFirst(), player);

        sprinklerData.getBlocks().add(block);

        Anime.killboardMessage(player, "beeswarm.sprinkler.success");

        val texture = Utils.getTexturedItemStack(sprinkler.getName());
        val entity = (ArmorStand) fb.getWorld().spawnEntity(block.getLocation(), EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        sendSprinkler(block, Bukkit.getOnlinePlayers());
    }

    private void sendSprinkler(Block block, Collection<? extends Player> players) {
        val field = fieldManager.getField(block);
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        new ModTransfer()
                .writeInt(block.getX())
                .writeInt(block.getZ())
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:add_sprinkler", players);
    }

    private void remove(Sprinkler sprinkler, Block block, Player player) {
        val uuid = player.getUniqueId();
        val sprinklers = active.get(sprinkler).get(uuid);

        sprinklers.remove(block);
        new ModTransfer()
                .writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .send("bss:remove_sprinkler");
    }

    public void removeAll(Sprinkler sprinkler, Player player) {
        val map = active.get(sprinkler);
        val uuid = player.getUniqueId();
        if (!map.containsKey(uuid)) return;

        val blocks = new HashSet<>(map.get(uuid));
        for (val block : blocks)
            remove(sprinkler, block, player);

        map.remove(uuid);
    }
4
    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        for (val v : active.values())
            for (val list : v.values())
                for (val b : list)
                    sendSprinkler(b, List.of(player));
    }

    @EventHandler
    public void onPlayerEquipShopItem(PlayerEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Sprinkler sprinkler)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        removeAll(sprinkler, user.getPlayer());
        user.getEquipment().put(User.Equipment.SPRINKLER, sprinkler);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);
        if (sprinkler != null) removeAll(sprinkler, player);
    }

    @RepeatingTask(period = 20)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public class SprinklerExecutor extends BukkitRunnable {
        final SortedMap<Integer, Sprinkler> rateMap = new TreeMap<>();
        int tick = 1;

        public SprinklerExecutor() {
            val sprinklers = active.keySet();
            for (val s : sprinklers)
                rateMap.put(s.getRate(), s);
        }

        @Override
        public void run() {
            val entries = rateMap.entrySet();
            for (val e : entries) {
                val k = e.getKey();
                val v = e.getValue();

                if (tick % k == 0) execute(v);
            }

            tick++;
            if (tick == rateMap.lastKey()) tick = 1;
        }

        private void execute(Sprinkler sprinkler) {
            val map = active.get(sprinkler).values();

            for (val blocks : map) {
                for (val b : blocks) {
                    val radius = sprinkler.getRadius();
                    val mid = b.getLocation().getBlock();
                    val loc1 = mid.getRelative(radius, -1, radius).getLocation();
                    val loc2 = mid.getRelative(-radius, -1, -radius).getLocation();

                    val volume = Utils.getVolume(loc1, loc2);
                    for (val l : volume) {
                        val fb = fieldManager.getFlowerBlock(l.getBlock());
                        if (fb != null) fb.increase();
                        // todo: spawn particles
                    }
                }
            }
        }
    }
}
