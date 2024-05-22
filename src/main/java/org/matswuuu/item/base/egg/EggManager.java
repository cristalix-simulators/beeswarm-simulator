package org.matswuuu.item.base.egg;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.invoice.TransactionCategory;

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = Egg.class, files = {"egg"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class EggManager implements InitializableManager, JsonDeserializer<Egg>{

    Map<Bee.Rarity, List<JsonElement>> beeTypes = new HashMap<>();
    BeeManager beeManager;

    @Override
    public void initialize() {
        for (val v : Bee.Rarity.VALUES)
            beeTypes.put(v, new ArrayList<>());

        val jsonArray = GsonUtility.getGsonArray("hive/beeType.json");
        for (val j : jsonArray) {
            val rarity = Bee.Rarity.valueOf(
                    j.getAsJsonObject().get("rarity").getAsString());

            beeTypes.get(rarity).add(j);
        }
    }

    private JsonElement getRandomJsonType(Bee.Rarity rarity) {
        val optional = beeTypes.entrySet().stream()
                .filter(e -> e.getKey().equals(rarity))
                .map(Map.Entry::getValue)
                .findFirst();

        if (optional.isEmpty())
            throw new RuntimeException(STR."no types found for \{rarity}");

        val types = optional.get();
        val random = new Random();
        return types.get(random.nextInt(types.size()));
    }

    private JsonElement getRandomJsonType(Egg egg) {
        return getRandomJsonType(egg.getRarity());
    }

    private JsonElement getJsonType(String beeType) {
        for (val v : beeTypes.values()) {
            for (val t : v) {
                if (t.getAsJsonObject().get("name").getAsString().equals(beeType))
                    return t;
            }
        }

        throw new RuntimeException(STR."no types found for \{beeType}");
    }

    public void hatch(String beeType, User user, int index, long bond) {
        val json = getJsonType(beeType);
        val newBee = beeManager.createBee(user, index, json);

        beeManager.increaseBond(user, newBee, bond);
    }

    public void hatch(Egg egg, User user, int index) {
        val json = getRandomJsonType(egg);
        beeManager.createBee(user, index, json);
    }

    public void transform(Egg egg, User user, int index, Bee bee) {
        val json = getRandomJsonType(egg);
        val newBee = beeManager.createBee(user, index, json);

        beeManager.increaseBond(user, newBee, bee.getBond());
    }

    public void transform(Bee.Rarity rarity, User user, int index, Bee bee, boolean gifted) {
        val json = getRandomJsonType(rarity);
        val newBee = beeManager.createBee(user, index, json);
        newBee.setGifted(gifted);

        beeManager.increaseBond(user, newBee, bee.getBond());
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        if (event.getCategory() != TransactionCategory.PET) return;

        val user = event.getUser();
        val name = event.getName();

        // todo: add to the description: if user doesnt have any
        //  empty slots replace bee in the first slot
        val index = user.getBees().entrySet().stream()
                .filter(Objects::nonNull)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(0);

        hatch(name, user, index, 0);
    }

    @Override
    public Egg deserialize(JsonElement json, Type type,
                           JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val rarity = Bee.Rarity.valueOf(jsonObject.get("rarity").getAsString());

        return new Egg(name, localizedName, description, rarity);
    }

}
