package org.matswuuu.item.craftable.usable.dice;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.User;

import java.io.File;
import java.util.HashMap;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItemManager {
    ItemManager itemManager;

    @Inject
    public DiceItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        val file = new File(CONFIG_PATH, "craftable/usable/diceItem.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val name = configSection.getString("name");
            val description = configSection.getString("description");
            val wordDescription = configSection.getString("wordDescription");

            val duration = configSection.getInt("duration");
            val percent = configSection.getDouble("percent");

            val costSection = config.getConfigurationSection(path + ".cost");
            val ymlCost = costSection.getValues(true);
            val cost = new HashMap<AbstractItem, Integer>();
            ymlCost.forEach((k, v) -> cost.put(itemManager.getItem(k), (Integer) v));

            itemManager.addItem(
                    new DiceItem(name, path, description, wordDescription, cost, duration, percent));
        }
    }
}