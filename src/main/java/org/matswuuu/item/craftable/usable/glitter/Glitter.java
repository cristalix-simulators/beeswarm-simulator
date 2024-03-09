package org.matswuuu.item.craftable.usable.glitter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.craftable.usable.UsableItem;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Glitter extends UsableItem {
    static String CHANNEL = "bss:glitter_use";
    double percent;

    public Glitter(String name, String localizedName, String description, String wordDescription,
                    Map<String, Integer> cost, double percent) {
        super(name, localizedName, description, wordDescription, cost, CHANNEL, 60 * 15);
        this.percent = percent;
    }

    public static class Deserializer implements JsonDeserializer<org.matswuuu.item.craftable.usable.dice.DiceItem> {
        @Override
        public org.matswuuu.item.craftable.usable.dice.DiceItem deserialize(JsonElement json, Type type,
                                                                            JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val percent = jsonObject.get("percent").getAsDouble();
            HashMap<String, Integer> cost = context.deserialize(jsonObject.get("cost"), HashMap.class);

            return new org.matswuuu.item.craftable.usable.dice.DiceItem(name, localizedName, description, wordDescription, cost, percent);
        }
    }

}
