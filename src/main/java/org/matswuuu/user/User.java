package org.matswuuu.user;

import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bee.Bee;
import org.matswuuu.item.Item;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter @Setter
public class User {
    private static final HashMap<UUID, User> players = new HashMap<>();

    private final UUID uuid;
    private final HashMap<Equipment, Item> equipment = new HashMap<>();
    private final HashMap<Item, Integer> items = new HashMap<>();
    private final Set<Bee> bees = new HashSet<>();

    private long pollen = 0L;
    private long honey = 0L;
    private long capacity = 0L;

    public User(UUID uuid) {
        this.uuid = uuid;

        players.put(uuid, this);
    }

    public static User getUser(Player player) {
        return players.get(player.getUniqueId());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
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

    public enum Equipment {
        HELMET,
        CHESTPLATE,
        LEGGINGS,
        BOOTS,
        TOOL,
        SPRINKLER
    }
}
