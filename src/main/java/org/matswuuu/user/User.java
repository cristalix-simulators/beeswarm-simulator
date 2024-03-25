package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bear.Quest;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;
import ru.cristalix.wada.util.ModTransfer;


import java.util.*;

import static org.matswuuu.bear.Quest.Requirement.COLLECT_ANY_POLLEN_FROM_FIELD;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    final Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    final Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    final Map<String, Amulet> amulets = new HashMap<>();
    final Map<AbstractItem, Integer> items = new HashMap<>();
    final Map<UUID, Bee> bees = new HashMap<>();
    final Map<String, EffectContainer> effects = new HashMap<>();
    final Map<UUID, Long> cooldowns = new HashMap<>();
    final Map<UUID, FieldMob> mobs = new HashMap<>();
    final Map<String, Quest> quests = new HashMap<>();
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

    public void changeHoneyAmount(long amount) {
        honey += amount;
    }

    public void changePollenAmount(long amount) {
        pollen += amount;
    }

    public void addBattlePoints(int amount) {
        battlePoints += amount;
    }

    public void changeItemAmount(AbstractItem item, int amount) {
        items.merge(item, amount, Integer::sum);
        val itemAmount = items.get(item);

        if (itemAmount <= 0) {
            items.remove(item);
            new ModTransfer()
                    .writeString(item.getName())
                    .send("bss:remove_item", getPlayer());
        } else {
            new ModTransfer()
                    .writeString(item.getName())
                    .writeInt(itemAmount)
                    .send("bss:update_item", getPlayer());
        }
    }

    public void changeStats(Stats stat, double percent) {
        stats.merge(stat, percent, Double::sum);

        // todo: send data to client
    }

    public void completeQuests(Quest.Requirement requirement, Map<String, Double> map) {
        for (val quest : quests.values())
            quest.complete(requirement, map);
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
