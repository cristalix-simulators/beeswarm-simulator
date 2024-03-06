package org.matswuuu.item.base.treat;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.base.treat.Treat;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TreatManager {
    ItemManager itemManager;

    @Inject
    public TreatManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"/base/treat.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new Gson();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val treat = gson.fromJson(l, Treat.class);
                itemManager.addItem(treat);
            }
        } catch (IOException ignore) {}
    }
}
