package org.matswuuu.item.craftable;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItemManager {
    ItemManager itemManager;
    Map<String, CraftableItem> craftableItems = new HashMap<>();

    @Inject
    public CraftableItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"/craftable/craftableItem.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(CraftableItem.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val craftableItem = gson.fromJson(l, CraftableItem.class);
                itemManager.addItem(craftableItem);
                craftableItems.put(craftableItem.getName(), craftableItem);
            }
        } catch (IOException ignore) {}
    }

    public class Deserializer implements JsonDeserializer<CraftableItem> {
        @Override
        public CraftableItem deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val cost = new HashMap<AbstractItem, Integer>();
            val costJson = jsonObject.get("cost").getAsJsonObject();
            for (val item : costJson.entrySet())
                cost.put(itemManager.getItem(item.getKey()), item.getValue().getAsInt());


            return new CraftableItem(name, localizedName, description, wordDescription, cost);
        }
    }
}