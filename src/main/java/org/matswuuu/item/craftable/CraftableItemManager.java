package org.matswuuu.item.craftable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
public class CraftableItemManager {
    private final ItemManager itemManager;
    @Getter
    private final Map<String, CraftableItem> craftableItems = new HashMap<>();

    @Inject
    public CraftableItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        val file = new File(CONFIG_PATH, "craftable/craftableItem.yml");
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

            val item = new CraftableItem(name, path, description, wordDescription, duration, cost);
            craftableItems.put(path, item);
            itemManager.addItem(item);
        }
    }
}