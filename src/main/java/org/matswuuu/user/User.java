package org.matswuuu.user;

import lombok.*;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.item.Item;
import org.matswuuu.item.shopItem.armor.Armor;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Getter @Setter
public class User {
    @Getter
    private static final HashMap<UUID, User> players = new HashMap<>();

    private final UUID uuid;
    private final HashMap<Stats, Double> stats =  new HashMap<>();
    private final HashMap<Equipment, Item> equipment = new HashMap<>();
    private final HashMap<Item, Integer> items = new HashMap<>();
    private final HashSet<Bee> bees = new HashSet<>();

    private long pollen = 0L;
    private long honey = 0L;
    private long capacity = 0L;

    public User(UUID uuid) {
        this.uuid = uuid;

        players.put(uuid, this);

        for (Stats value : Stats.values()) {
            stats.put(value, value.getValue());
        }
    }

    public static User getUser(Player player) {
        return players.get(player.getUniqueId());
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

        double all;
        double h;

        all = collected + fb.getValue() * stats.get(pMultiplier);

        if (pollen + all > capacity) {
            Anime.killboardMessage(getPlayer(), "§cРюкзак полный!");
            return;
        }

        h = all * stats.get(pInstant);
        all -= h;

        honey += (long) h;

        h = all * stats.get(Stats.INSTANT_CONVERSION);
        pollen += (long) (all - h);
    }

    public void addItem(Item item, int amount) {
        int newAmount = items.get(item) + amount;

        items.put(item, newAmount);
    }

    public void removeItem(Item item, int amount) {
        int newAmount = items.get(item) - amount;

        if (newAmount == 0) items.remove(item);
        else items.replace(item, newAmount);
    }

    public void updateCapacity() {
        Armor armor = (Armor) equipment.get(Equipment.CHESTPLATE);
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
            players.values().forEach(u -> {
                Player player = u.getPlayer();

                new ModTransfer()
                        .writeString(Utils.format(u.getHoney()))
                        .send("beeswarm:update_honey", player);

                new ModTransfer()
                        .writeLong(u.getPollen())
                        .writeLong(u.getCapacity())
                        .writeString(Utils.format(u.getPollen()))
                        .writeString(Utils.format(u.getCapacity()))
                        .send("beeswarm:update_pollen", player);
            });
        }
    }
}
