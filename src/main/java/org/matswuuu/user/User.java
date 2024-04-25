package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bear.Quest;
import org.matswuuu.event.player.PlayerStatsChangeEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.user.badge.BadgeLevel;
import ru.cristalix.wada.util.ModTransfer;


import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    final Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    final Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    final Map<Integer, Bee> bees = new HashMap<>();
    final Map<String, Amulet> amulets = new HashMap<>();
    final Map<AbstractItem, Integer> items = new HashMap<>();
    final Map<String, EffectContainer> effects = new HashMap<>();
    final Map<UUID, Long> cooldowns = new HashMap<>();
    final Map<UUID, EnemyMob> mobs = new HashMap<>();
    final Map<String, Quest> quests = new HashMap<>();
    final Map<String, BadgeLevel> badges = new HashMap<>();
    final UUID uuid;

    double pollen = 0L;
    double honey = 0L;
    double capacity = 0L;
    int battlePoints = 0;

    boolean converting = false;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.values())
            stats.put(value, value.getDefaultValue());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public void changeHoneyAmount(double amount) {
        honey += amount;
    }

    public void changePollenAmount(double amount) {
        pollen += amount;
    }

    public void addBattlePoints(int amount) {
        battlePoints += amount;
    }

    public void setItem(AbstractItem item, int itemAmount) {
        val contained = items.containsKey(item);
        val player = getPlayer();

        val outData = new ModTransfer().writeString(item.getName());
        if (itemAmount <= 0) {
            items.remove(item);

            outData.send("bss:remove_item", player);
        } else if (!contained)
            outData.writeInt(item.getIndex())
                    .writeString(item.getLocalizedName())
                    .writeString(item.getDescription())
                    .writeString(item.getClass().getSimpleName())
                    .writeBoolean(item instanceof UsableItem)
                    .writeBoolean(item instanceof RepeatableUsableItem)
                    .writeInt(items.get(item))
                    .send("bss:add_item", player);
        else
            outData.writeInt(itemAmount)
                    .send("bss:update_item", player);
    }

    public void changeItemAmount(AbstractItem item, int amount) {
        items.merge(item, amount, Integer::sum);
        val itemAmount = items.get(item);

        setItem(item, itemAmount);
    }

    public void changeStats(Stats stat, double percent) {
        stats.merge(stat, percent, Double::sum);

        val player = getPlayer();
        val value = stats.get(stat);
        new ModTransfer()
                .writeInt(stat.getIndex())
                .writeDouble(value)
                .send("bss:update_stat", player);

        new PlayerStatsChangeEvent(player, stat, value);
    }

    public void damage(double damage) {
        val player = getPlayer();
        player.damage(damage - damage * stats.get(Stats.DEFENSE));

        val vector = player.getLocation().toVector().multiply(-0.01);
        vector.setY(vector.getY() * -0.01);
        player.setVelocity(vector);
    }

    public void complete(Quest.Requirement requirement, Map<String, Double> map) {
        for (val quest : quests.values())
            quest.complete(requirement, map);

        for (val badge : badges.values())
            badge.complete(requirement, map);
    }

    public void setCooldown(UUID key) {
        cooldowns.put(key, System.currentTimeMillis());
    }

    public void sendMessage(String message) {
        getPlayer().sendMessage(message);
    }

    public enum Equipment {
        HAT,
        BAG,
        BELT,
        BOOTS,
        TOOL,
        SPRINKLER
    }
}
