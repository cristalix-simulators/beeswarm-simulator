package org.matswuuu.item.base.treat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.treat.Treat;

import java.io.File;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
public class TreatManager {
    private final ItemManager itemManager;

    @Inject
    public TreatManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        val file = new File(CONFIG_PATH, "base/treat.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val name = configSection.getString("name");
            val description = configSection.getString("description");
            val wordDescription = configSection.getString("wordDescription");

            val bond = configSection.getInt("bond");

            itemManager.addItem(
                    new Treat(name, path, description, wordDescription, bond));
        }
    }
}
