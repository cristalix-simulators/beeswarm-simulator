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
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EggManager {
    BeeManager beeManager;
    Map<Bee.Rarity, List<JsonElement>> beeTypes = new HashMap<>();

    @Inject
    public EggManager(BeeManager beeManager) {
        this.beeManager = beeManager;

        val values = Bee.Rarity.values();
        for (val v : values)
            beeTypes.put(v, new ArrayList<>());

        val jsonArray = (JsonArray) GsonUtility.getGsonArray("hive/beeType.json");
        for (val j : jsonArray) {
            val rarity = Bee.Rarity.valueOf(
                    j.getAsJsonObject().get("rarity").getAsString());

            beeTypes.get(rarity).add(j);
        }
    }

    private JsonElement getJsonType(Egg egg) {
        val optional = beeTypes.entrySet().stream()
                .filter(e -> e.getKey().equals(egg.getRarity()))
                .map(Map.Entry::getValue)
                .findFirst();

        if (optional.isEmpty())
            throw new RuntimeException(STR."no types found for \{egg.getRarity()}");

        val types = optional.get();
        val random = new Random();
        return types.get(random.nextInt(types.size()));
    }

    public void hatch(Egg egg, User user, int index) {
        val json = getJsonType(egg);
        beeManager.createBee(user, index, json);
    }

    public void hatch(Egg egg, User user, int index, Bee bee) {
        val json = getJsonType(egg);
        val newBee = beeManager.createBee(user, index, json);

        newBee.increaseBond(bee.getBond());
    }
}
