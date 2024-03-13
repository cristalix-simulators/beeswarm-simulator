package org.matswuuu.item.craftable.usable.fieldboost.glitter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;
import org.matswuuu.user.Stats;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Glitter extends FieldBoostItem {
    static String CHANNEL = "bss:glitter_use";

    public Glitter(String name, String localizedName, String description, String wordDescription,
                    Map<String, Integer> cost, double duration, double percent) {
        super(name, localizedName, description, wordDescription, cost, CHANNEL, duration, 1, percent);
    }

    @GsonDeserializer(clazz = Glitter.class, files = {"glitter"})
    public static class Deserializer implements JsonDeserializer<Glitter> {
        @Override
        public Glitter deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val duration = jsonObject.get("duration").getAsDouble();
            val percent = jsonObject.get("percent").getAsDouble();
            HashMap<String, Integer> cost = context.deserialize(jsonObject.get("cost"), HashMap.class);

            return new Glitter(name, localizedName, description, wordDescription, cost, duration, percent);
        }
    }

}
