package org.matswuuu.user;

import lombok.*;
import me.func.mod.Anime;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.item.Item;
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
    private final Map<Stats, Double> stats =  new HashMap<>();
    private final Map<Class<? extends Ability>, Effect> effects =  new ConcurrentHashMap<>();
    private final Map<Equipment, Item> equipment = new HashMap<>();
    private final Map<Item, Integer> items = new LinkedHashMap<>();
    private final Set<Bee> bees = new HashSet<>();

    private long pollen = 0L;
    private long honey = 0L;
    private long capacity = 0L;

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

        var all = collected + fb.getValue() * stats.get(pMultiplier);

        if (pollen + all > capacity) {
            Anime.killboardMessage(getPlayer(), "§cРюкзак полный!");
            return;
        }

        var h = all * stats.get(pInstant);
        honey += (long) h;

        all -= h;

        h = all * stats.get(Stats.INSTANT_CONVERSION);
        honey += (long) h;

        pollen += (long) (all - h);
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
                System.out.println(u.getStats().get(Stats.POLLEN));
                new ModTransfer()
                        .writeString(Utils.format(u.getHoney()))
                        .send("beeswarm:update_honey", player);

                new ModTransfer()
                        .writeDouble((double) u.getPollen() / u.getCapacity())
                        .writeString(Utils.format(u.getPollen()))
                        .writeString(Utils.format(u.getCapacity()))
                        .send("beeswarm:update_pollen", player);
            });
        }
    }
}
