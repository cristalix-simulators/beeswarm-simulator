package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.matswuuu.bear.Quest;
import org.matswuuu.events.player.PlayerStatsChangeEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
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

    public void changeItemAmount(AbstractItem item, int amount) {
        items.merge(item, amount, Integer::sum);
        val itemAmount = items.get(item);
        // todo: send additem packet if item was null
        if (itemAmount <= 0) {
            items.remove(item);

            new ModTransfer()
                    .writeString(item.getName())
                    .send("bss:remove_item", getPlayer());
        } else
            new ModTransfer()
                    .writeString(item.getName())
                    .writeInt(itemAmount)
                    .send("bss:update_item", getPlayer());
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

        val vector = player.getLocation().getDirection().multiply(-0.3);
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

    public enum Equipment {
        HAT,
        BAG,
        BELT,
        BOOTS,
        TOOL,
        SPRINKLER
    }
}
