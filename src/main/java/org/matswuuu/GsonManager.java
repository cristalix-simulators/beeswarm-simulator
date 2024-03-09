package org.matswuuu;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import it.unimi.dsi.fastutil.Hash;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GsonManager {
    Gson gson;

    @Inject
    public GsonManager() {
        gson = new GsonBuilder()
                .registerTypeAdapter(HashMap.class, new CostDeserializer())
                .registerTypeAdapter(EnumMap.class, new BuffsDeserializer())
                .create();
    }

    public class CostDeserializer implements JsonDeserializer<HashMap<String, Integer>> {
        @Override
        public HashMap<String, Integer> deserialize(JsonElement jsonElement, Type type,
                                                  JsonDeserializationContext context) {
            val cost = new HashMap<String, Integer>();
            val jsonObject = jsonElement.getAsJsonObject();

            for (val s : jsonObject.entrySet())
                cost.put(s.getKey(), s.getValue().getAsInt());

            return cost;
        }
    }

    public class BuffsDeserializer implements JsonDeserializer<EnumMap<Stats, Double>> {
        @Override
        public EnumMap<Stats, Double> deserialize(JsonElement jsonElement, Type type,
                                                  JsonDeserializationContext context) {
            val buffs = new EnumMap<Stats, Double>(Stats.class);
            val jsonObject = jsonElement.getAsJsonObject();

            for (val s : jsonObject.entrySet())
                buffs.put(Stats.valueOf(s.getKey()), s.getValue().getAsDouble());

            return buffs;
        }
    }
}

