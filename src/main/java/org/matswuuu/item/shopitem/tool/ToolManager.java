package org.matswuuu.item.shopitem.tool;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.matswuuu.BeeSwarm;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.shop.ShopManager;
import org.matswuuu.item.shopitem.sprinkler.Sprinkler;
import org.matswuuu.item.shopitem.sprinkler.SprinklerManager;
import org.matswuuu.user.Badge;
import org.matswuuu.user.Stats;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ToolManager {
    ItemManager itemManager;
    GsonManager gsonManager;

    @Inject
    public ToolManager(ItemManager itemManager, GsonManager gsonManager) {
        this.itemManager = itemManager;
        this.gsonManager = gsonManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"shopitem/tool/tool.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(Tool.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val tool = gson.fromJson(l, Tool.class);
                itemManager.addItem(tool);
            }
        } catch (IOException ignore) {}
    }

    public class Deserializer implements JsonDeserializer<Tool> {
        @Override
        public Tool deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val price = jsonObject.get("price").getAsLong();
            val shop = jsonObject.get("shop").getAsString();
            val patches = jsonObject.get("patches").getAsInt();
            val pollen = jsonObject.get("pollen").getAsInt();
            val cooldown = jsonObject.get("cooldown").getAsDouble();
            val pattern = jsonObject.get("pattern").getAsString();
            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            val gson = gsonManager.getGson();
            var buffs = gson.fromJson(jsonObject.get("buffs"), EnumMap.class);
            if (buffs == null) buffs = new EnumMap<Stats, Double>(Stats.class);
            var shopCost = gson.fromJson(jsonObject.get("shopCost"), HashMap.class);
            if (shopCost == null) shopCost = new HashMap<>();

            return new Tool(name, localizedName, description, wordDescription,
                    shop, price, loc, shopCost, buffs, patches, pollen, pattern, cooldown);
        }
    }
}
