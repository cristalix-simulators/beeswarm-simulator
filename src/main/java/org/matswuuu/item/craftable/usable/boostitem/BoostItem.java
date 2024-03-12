package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.reflect.TypeToken;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItem extends UsableItem implements Effect {
    public static final String CHANNEL = "bss:boostitem_use";

    String name;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    Set<String> stop;

    public BoostItem(String name, String localizedName, String description, String wordDescription,
                     Map<String, Integer> cost, double duration, Map<Stats, Double> buffs,
                     Set<String> stop) {
        super(name, localizedName, description, wordDescription, cost, CHANNEL, duration);
        this.name = name;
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

            Map<Stats, Double> buffs = GsonUtility.getGson(jsonObject.get("buffs"),
                    new TypeToken<EnumMap<Stats, Double>>(){}.getType());
            Map<String, Integer> cost = context.deserialize(jsonObject.get("cost"), HashMap.class);

            var stop = new HashSet<String>();
            if (jsonObject.has("stop"))
                stop = context.deserialize(jsonObject.get("stop").getAsJsonArray(), Set.class);

            return new BoostItem(name, localizedName, description, wordDescription, cost,
                    duration, buffs, stop);
        }
    }
}
