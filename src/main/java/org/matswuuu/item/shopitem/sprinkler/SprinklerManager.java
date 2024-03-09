package org.matswuuu.item.shopitem.sprinkler;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.apache.commons.io.IOUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.item.shopitem.shop.ShopManager;
import org.matswuuu.user.Badge;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerManager {
    UserManager userManager;
    ItemManager itemManager;
    ShopManager shopManager;
    FieldManager fieldManager;
    Map<Sprinkler, Map<UUID, List<Block>>> active = new HashMap<>();

    @Inject
    public SprinklerManager(UserManager userManager, ItemManager itemManager,
                            ShopManager shopManager, FieldManager fieldManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.shopManager = shopManager;
        this.fieldManager = fieldManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"shopitem/sprinkler/sprinkler.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(Sprinkler.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val sprinkler = gson.fromJson(l, Sprinkler.class);

                active.put(sprinkler, new HashMap<>());
                itemManager.addItem(sprinkler);
            }
        } catch (IOException ignore) {}

        new SprinklerExecutor().runTaskTimer(BeeSwarm.instance, 0, 20);

        ModTransfer.registerChannel("bss:place_sprinkler", (p, data) -> use(p));
    }

    public void use(Player player) {
        val user = userManager.getUser(player);
        val uuid = user.getUuid();
        val sprinkler = (Sprinkler) user.getEquipment().get(User.Equipment.SPRINKLER);

        if (sprinkler == null) {
            Anime.killboardMessage(player, "§cУ Вас нет разбрызгивателя");
            return;
        }

        val pLoc = player.getLocation();
        val block = pLoc.getBlock();
        val fb = fieldManager.getBlock(pLoc.clone().add(0, -1, 0).getBlock());

        if (fb == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на полe");
            return;
        }

        val sprinklers = active.get(sprinkler);
        val blocks = sprinklers.get(uuid);
        if (blocks == null)
            sprinklers.put(uuid, List.of(block));
        else {
            for (val b : blocks) {
                if (b.getLocation().distanceSquared(block.getLocation()) < 49) {
                    Anime.killboardMessage(player, "§cСлишком близко!");
                    return;
                }
            }

            if (blocks.size() == sprinkler.getCount())
                remove(sprinkler, blocks.getFirst(), player);

            blocks.add(block);
        }

        Anime.killboardMessage(player, "§aВы установили разбрызгиватель!");
        block.setType(sprinkler.getMaterial());
    }

    private void remove(Sprinkler sprinkler, Block block, Player player) {
        val uuid = player.getUniqueId();
        val sprinklers = active.get(sprinkler).get(uuid);

        sprinklers.remove(block);
        block.setType(Material.AIR);
    }

    public void removeAll(Sprinkler sprinkler, Player player) {
        val map = active.get(sprinkler);
        val uuid = player.getUniqueId();
        if (!map.containsKey(uuid)) return;

        for (Block block : map.get(uuid))
            remove(sprinkler, block, player);

        map.remove(uuid);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    private class SprinklerExecutor extends BukkitRunnable {
        final SortedMap<Integer, Sprinkler> rateMap = new TreeMap<>();
        int tick = 1;

        public SprinklerExecutor() {
            active.keySet().forEach(s -> rateMap.put(s.getRate(), s));
        }

        @Override
        public void run() {
            rateMap.forEach((k, v) -> {
                if (tick % k == 0) execute(v);
            });

            tick++;
            if (tick == rateMap.lastKey()) tick = 1;
        }

        private void execute(Sprinkler sprinkler) {
            active.get(sprinkler).values().forEach(blocks -> blocks.forEach(b -> {
                val radius = sprinkler.getRadius();
                val mid = b.getLocation().getBlock();
                val loc1 = mid.getRelative(radius,-1, radius).getLocation();
                val loc2 = mid.getRelative(-radius,-1, -radius).getLocation();

                Utils.getVolume(loc1, loc2).forEach(l -> {
                    val fb = fieldManager.getBlock(l.getBlock());

                    // todo: spawn particles
                    if (fb != null) fb.increase();
                });
            }));
        }
    }

    public class Deserializer implements JsonDeserializer<Sprinkler> {
        @Override
        public Sprinkler deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val price = jsonObject.get("price").getAsLong();
            val count = jsonObject.get("count").getAsInt();
            val radius = jsonObject.get("radius").getAsInt();
            val power = jsonObject.get("power").getAsInt();
            val rate = jsonObject.get("rate").getAsInt();
            val badge = Badge.valueOf(
                    jsonObject.get("badge").getAsString());
            val material = Material.valueOf(
                    jsonObject.get("material").getAsString());

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new Sprinkler(name, localizedName, description, wordDescription,
                    price, loc, count, radius, power, rate, badge, material);
        }
    }
}
