package org.matswuuu.item.base.egg;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EggManager {
    ItemManager itemManager;
    BeeManager beeManager;
    Map<Bee.Rarity, List<JsonElement>> beeTypes = new HashMap<>();

    @Inject
    public EggManager(ItemManager itemManager, BeeManager beeManager) {
        this.itemManager = itemManager;
        this.beeManager = beeManager;

        val values = Bee.Rarity.values();
        for (val v : values)
            beeTypes.put(v, new ArrayList<>());

        val jsonArray = (JsonArray) GsonUtility.getGsonArray("hive/beeType.json");
        for (val j : jsonArray) {
            val obj = (JsonObject)j;
            val rarity = Bee.Rarity.valueOf(
                    obj.get("rarity").getAsString());

            beeTypes.get(rarity).add(j);
        }
    }

    private JsonElement getJsonType(Egg egg) {
        val types = beeTypes.entrySet().stream()
                .filter(e -> e.getKey().equals(egg.getRarity()))
                .map(Map.Entry::getValue)
                .findFirst()
                .get();

        val random = new Random();
        return types.get(random.nextInt(types.size()));
    }

    public void hatch(Egg egg, User user, UUID slotUUID) {
        val json = getJsonType(egg);
        beeManager.createBee(slotUUID, json, user);
    }

    public void hatch(Egg egg, User user, Bee bee) {
        val json = getJsonType(egg);
        val newBee = beeManager.createBee(bee.getUuid(), json, user);

        beeManager.increaseBond(newBee, bee.getBond());
    }
}
