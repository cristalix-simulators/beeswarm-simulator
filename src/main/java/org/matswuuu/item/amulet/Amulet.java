package org.matswuuu.item.amulet;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Amulet extends AbstractItem {
    String amuletType;
    Map<Stats, Double> buffs;

    public Amulet(String name, String localizedName, String description, String wordDescription, String amuletType,
                  Map<Stats, Double> buffs) {
        super(name, localizedName, description, wordDescription);
        this.amuletType = amuletType;
        this.buffs = buffs;
    }

    @GsonDeserializer(clazz = Amulet.class, files = {"moonAmulet", "antChallenge", "kingBeetle", "stumpSnail", "stickBug"})
    public static class Deserializer implements JsonDeserializer<Amulet> {
        @Override
        public Amulet deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val amuletType = jsonObject.get("type").getAsString();
            Map<Stats, double[]> possibleGuaranteedBuffs = GsonUtility.getGson(jsonObject.get("guaranteedBuffs"),
                    new TypeToken<EnumMap<Stats, double[]>>(){}.getType());
            Map<Stats, double[]> possibleBuffs = GsonUtility.getGson(jsonObject.get("buffs"),
                    new TypeToken<EnumMap<Stats, double[]>>(){}.getType());

            val buffs = new EnumMap<Stats, Double>(Stats.class);

            val random = new Random();

            val entries1 = possibleGuaranteedBuffs.entrySet();
            for (val e : entries1) {
                val bounds = e.getValue();
                val b1 = bounds[0];
                val b2 = bounds[1];

                buffs.put(e.getKey(), b1 + Math.floor(random.nextDouble(b2) * 100) / 100);
            }

            val entries2 = new ArrayList<>(possibleBuffs.entrySet());
            Collections.shuffle(entries2);
            val amount = entries2.size() / 2;

            for (int i = 0; i < amount; i++) {
                val e = entries2.get(i);

                val bounds = e.getValue();
                val b1 = bounds[0];
                val b2 = bounds[1];

                buffs.put(e.getKey(), b1 + Math.floor(random.nextDouble(b2) * 100) / 100);
            }

            return new Amulet(name, localizedName, description, wordDescription, amuletType, buffs);
        }
    }
}
