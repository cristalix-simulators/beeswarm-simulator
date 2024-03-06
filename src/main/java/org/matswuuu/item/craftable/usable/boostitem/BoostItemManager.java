package org.matswuuu.item.craftable.usable.boostitem;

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
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.user.Stats;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItemManager {
    ItemManager itemManager;
    Map<String, BoostItem> boostItems = new HashMap<>();

    @Inject
    public BoostItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"/craftable/usable/boostItem.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(BoostItem.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val boostItem = gson.fromJson(l, BoostItem.class);
                itemManager.addItem(boostItem);
                boostItems.put(boostItem.getName(), boostItem);
            }
        } catch (IOException ignore) {}
    }

    public class Deserializer implements JsonDeserializer<BoostItem> {
        @Override
        public BoostItem deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val duration = jsonObject.get("duration").getAsInt();

            val cost = new HashMap<AbstractItem, Integer>();
            val costJson = jsonObject.get("cost").getAsJsonObject();
            for (val item : costJson.entrySet())
                cost.put(itemManager.getItem(item.getKey()), item.getValue().getAsInt());

            val buffs = new EnumMap<Stats, Double>(Stats.class);
            val buffsJson = jsonObject.get("buffs").getAsJsonObject();
            for (val buff : buffsJson.entrySet())
                buffs.put(Stats.valueOf(buff.getKey()), buff.getValue().getAsDouble());

            val stop = new HashSet<BoostItem>();
            if (jsonObject.has("stop")) {
                val stopJson = jsonObject.get("stop").getAsJsonArray();
                for (val s : stopJson)
                    stop.add((BoostItem) itemManager.getItem(s.getAsString()));
            }

            return new BoostItem(name, localizedName, description, wordDescription, cost,
                    duration, buffs, stop);
        }
    }
}