package org.matswuuu.item.craftable.usable.boostitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;

import java.io.File;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
public final class BoostItemManager {
    private final ItemManager itemManager;
    private final Map<String, BoostItem> boostItems = new HashMap<>();

    @Inject
    public BoostItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        val file = new File(CONFIG_PATH, "craftable/usable/boostItem.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val name = configSection.getString("name");
            val description = configSection.getString("description");
            val wordDescription = configSection.getString("wordDescription");

            val duration = configSection.getInt("duration");

            val costSection = config.getConfigurationSection(path + ".cost");
            val ymlCost = costSection.getValues(true);
            val cost = new HashMap<AbstractItem, Integer>();
            ymlCost.forEach((k, v) -> cost.put(itemManager.getItem(k), (Integer) v));

            val buffsSection = config.getConfigurationSection(path + ".buffs");
            val ymlBuffs = buffsSection.getValues(true);
            val buffs = new EnumMap<Stats, Double>(Stats.class);
            ymlBuffs.forEach((k, v) -> buffs.put(Stats.valueOf(k), (Double) v));

            val stop = new LinkedList<>();
            if (configSection.contains("stop")) {
                configSection.getStringList("stop")
                        .forEach(n -> stop.add(itemManager.getItem(n)));
            }

//            val usableItem = new BoostItem(name, path, description, wordDescription, duration, cost, buffs, stop);
//            boostItems.put(path, usableItem);
//            itemManager.addItem(usableItem);
        }
    }
}