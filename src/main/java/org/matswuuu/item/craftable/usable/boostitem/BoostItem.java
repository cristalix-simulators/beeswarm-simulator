package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.DurationalItem;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItem extends DurationalItem implements Effect, UsableItem {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    Set<String> stop;

    public BoostItem(String name, String localizedName, String description, String wordDescription,
                     Map<String, Integer> cost, double duration, Map<Stats, Double> buffs,
                     Set<String> stop) {
        super(name, localizedName, description, wordDescription, cost, duration);
        this.effectName = name;
        this.buffs = buffs;
        this.duration = duration;

        this.stop = stop;
    }

    @GsonDeserializer(clazz = BoostItem.class, files = {"boostItem"})
    public static class Deserializer implements JsonDeserializer<BoostItem> {

        @Override
        public BoostItem deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val duration = jsonObject.get("duration").getAsInt();

            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
            val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

            Set<String> stop = jsonObject.has("stop") ?
                context.deserialize(jsonObject.get("stop").getAsJsonArray(), Set.class) :
                new HashSet<>();

            return new BoostItem(name, localizedName, description, wordDescription, cost,
                    duration, buffs, stop);
        }

    }

}
