package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.file.YamlConstructor;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.Field;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@SuppressWarnings("unchecked")
public class WorldsManager {
    public WorldsManager() {
        val file = new File(CONFIG_PATH, "worlds.yml");
        val config = YamlConfiguration.loadConfiguration(file);

        for (val path : config.getKeys(false)) {
            val configSection = config.getConfigurationSection(path);
            val localizedName = configSection.getString("localizedName");
            val spawn = configSection.getIntegerList("spawn");

            val structures = new HashSet<Structure>();
            if (configSection.contains("structures")) {
                val structuresSection = config.getConfigurationSection(path + ".structures");

                if (structuresSection.contains("boosters")) {
                    val boostersSection = structuresSection.getConfigurationSection("boosters");
                    boostersSection.getValues(true).forEach((k, v) -> {
                        val section = boostersSection.getConfigurationSection(k);
                        val loc = section.getIntegerList("loc");
                        val color = Field.FieldColor.valueOf(section.getString("color"));

                        structures.add(new Booster(loc.get(0), loc.get(1), loc.get(2), color));
                    });
                }

                if (structuresSection.contains("instant_converters")) {
                    structuresSection.getList("instant_converters").forEach(l -> {
                        val loc = (List<Integer>) l;
                        structures.add(new InstantConverter(loc.get(0), loc.get(1), loc.get(2), 0));
                    });
                }
            }

            new LocationWorld(path, localizedName, spawn.get(0), spawn.get(1), spawn.get(2), structures);
        }
    }
}
