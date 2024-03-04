package org.matswuuu.item.base.egg;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.ItemManager;

import java.io.File;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
public class EggManager {
    private final ItemManager itemManager;

    @Inject
    public EggManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        val file = new File(CONFIG_PATH, "base/egg.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val name = configSection.getString("name");
            val description = configSection.getString("description");
            val wordDescription = configSection.getString("wordDescription");

//            val rarity = BeeType.Rarity.valueOf(
//                    configSection.getString("rarity"));
//
//            itemManager.addItem(
//                    new Egg(name, path, description, wordDescription, rarity));
        }
    }

//    public BeeType hatch(Egg egg) {
//        val types = Arrays.stream(BeeType.values())
//                .filter(b -> b.getRarity().equals(egg.getRarity()))
//                .collect(Collectors.toList());
//        // todo: choose random section from bee type yml file
//        val random = new Random();
//        return types.get(random.nextInt(types.size()));
//    }
}
