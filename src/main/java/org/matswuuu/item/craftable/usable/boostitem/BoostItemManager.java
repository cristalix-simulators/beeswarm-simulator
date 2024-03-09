package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.apache.commons.io.IOUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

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
    UserManager userManager;
    ItemManager itemManager;
    GsonManager gsonManager;
    Map<String, BoostItem> boostItems = new HashMap<>();

    @Inject
    public BoostItemManager(UserManager userManager, ItemManager itemManager,
                            GsonManager gsonManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.gsonManager = gsonManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"craftable/usable/boostItem.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(BoostItem.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val item = gson.fromJson(l, BoostItem.class);
                itemManager.addItem(item);
                boostItems.put(item.getName(), item);
            }
        } catch (IOException ignore) {}

        ModTransfer.registerChannel(BoostItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    private void use(AbstractItem usableItem, Player player) {
        val user = userManager.getUser(player);
        val effects = user.getEffects();

        val stop = ((BoostItem) usableItem).getStop();
        for (val item : stop) {
            val itemName = item.getName();
            val effect = effects.get(itemName);

            if (effect != null) effect.remove(user);
        }

        for (val item : boostItems.values()) {
            if (item.getStop().equals(usableItem) &&
                    effects.containsKey(item.getName())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

//        Boost.super.activate(user);
        userManager.removeItem(user, usableItem, 1);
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

            val gson = gsonManager.getGson();
            val buffs = gson.fromJson(jsonObject.get("buffs"), EnumMap.class);
            HashMap<String, Integer> cost = context.deserialize(jsonObject.get("cost"), HashMap.class);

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