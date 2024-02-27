package org.matswuuu.user;

import lombok.*;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.item.shopItem.armor.Armor;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter @Setter
public class User {
    @Getter
    private static final Map<UUID, User> users = new ConcurrentHashMap<>();

    private final UUID uuid;
    private final Map<Stats, Double> stats =  new LinkedHashMap<>();
    private final Map<String, Effect> effects =  new ConcurrentHashMap<>();
    private final Map<String, Long> cooldowns =  new ConcurrentHashMap<>();
    private final Map<Equipment, Item> equipment = new HashMap<>();
    private final Map<Item, Integer> items = new LinkedHashMap<>();
    private final Set<Bee> bees = new HashSet<>();

    private double pollen = 0L;
    private double honey = 0L;
    private double capacity = 0L;

    private boolean converting = false;
    private boolean onPollen = false;

    public User(UUID uuid) {
        this.uuid = uuid;

        users.put(uuid, this);

        for (val value : Stats.values()) {
            stats.put(value, value.getValue());
        }
    }

    public static User getUser(Player player) {
        return users.get(player.getUniqueId());
    }

    public static void openInventory(Player player, ModTransfer data) {
        val user = getUser(player);

        val outData = new ModTransfer();
        user.getItems().forEach((item, amount) -> {
            if (!(item instanceof ShopItem)) {
                val name = item instanceof Enum<?> ? ((Enum<?>) item).name() : item.getLocalizedName();
                outData
                        .writeString(name)
                        .writeString(Utils.format(amount))
                        .writeString(item.getName())
                        .writeString(item.getDescription())
                        .writeBoolean(item instanceof Usable);
            }
        });

        outData.send("beeswarm:inventory", player);
    }

    public static void inventoryUse(Player player, ModTransfer data) {
        val user = getUser(player);
        val item = (Usable) Item.getItem(data.readString());
        item.use(user);
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public void addPollen(FlowerBlock fb, double collected) {
        Stats pMultiplier = null;
        Stats pInstant = null;

        switch (fb.getColor()) {
            case RED:
                pMultiplier = Stats.RED_POLLEN;
                pInstant = Stats.INSTANT_RED_CONVERSION;
                break;
            case BLUE:
                pMultiplier = Stats.BLUE_POLLEN;
                pInstant = Stats.INSTANT_BLUE_CONVERSION;
                break;
            case WHITE:
                pMultiplier = Stats.WHITE_POLLEN;
                pInstant = Stats.INSTANT_WHITE_CONVERSION;
                break;
        }

        var all = (collected + fb.getValue() * stats.get(pMultiplier)) * stats.get(Stats.POLLEN);

        all += all * fb.getBoostPercent();
        if (fb.getGoo() != 0) honey += all * 0.4;

        if (pollen + all > capacity) {
            capacity = pollen;
            Anime.killboardMessage(getPlayer(), "§cРюкзак полный!");
            return;
        }

        var h = all * stats.get(pInstant);
        honey += h;

        all -= h;

        h = all * stats.get(Stats.INSTANT_CONVERSION);
        honey += h;

        pollen += all - h;
    }

    public void addItem(Item item, int amount) {
        val newAmount = items.get(item) + amount;

        items.put(item, newAmount);
    }

    public void removeItem(Item item, int amount) {
        val newAmount = items.get(item) - amount;

        if (newAmount == 0) items.remove(item);
        else items.replace(item, newAmount);
    }

    public void updateCapacity() {
        val armor = (Armor) equipment.get(Equipment.CHESTPLATE);
        capacity = armor.getCapacity();
    }

    public enum Equipment {
        HELMET,
        CHESTPLATE,
        BELT,
        BOOTS,
        TOOL,
        SPRINKLER
    }

    @Thread(period = 20)
    public static class HudUpdater extends BukkitRunnable {
        @Override
        public void run() {
            users.values().forEach(u -> {
                val player = u.getPlayer();

                new ModTransfer()
                        .writeString(Utils.format(u.getHoney()))
                        .send("beeswarm:update_honey", player);

                new ModTransfer()
                        .writeDouble(u.getPollen() / u.getCapacity())
                        .writeString(Utils.format(u.getPollen()))
                        .writeString(Utils.format(u.getCapacity()))
                        .send("beeswarm:update_pollen", player);

                StringBuilder stat = new StringBuilder();
                for (val entry : u.getStats().entrySet()) {
                    stat.append(entry.getKey().getName()).append(" §c").append(entry.getValue()).append("\n");
                }

                new ModTransfer()
                        .writeString(stat.toString())
                        .send("beeswarm:update_stats", player);
            });
        }
    }
}
