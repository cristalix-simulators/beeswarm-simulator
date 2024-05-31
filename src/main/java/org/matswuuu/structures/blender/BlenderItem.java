package org.matswuuu.structures.blender;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderItem {

    long timeStarted;
    long timeCompleted;
    String itemName;
    int amount;

    public BlenderItem(long timeCompleted, String itemName, int amount) {
        this.timeStarted = System.currentTimeMillis() - timeCompleted;
        this.timeCompleted = timeCompleted;
        this.itemName = itemName;
        this.amount = amount;
    }

    public BlenderItem(String itemName, int amount) {
        this(0, itemName, amount);
    }

    public long getTimeCompleted() {
        return System.currentTimeMillis() - timeStarted;
    }

    public boolean isEnded() {
        return getTimeCompleted() >= amount * 1_000 * 60 * 5L;
    }

    @GsonSerializer
    public static class Serializer implements JsonSerializer<BlenderItem> {

        @Override
        public JsonElement serialize(BlenderItem blenderItem, Type type,
                                     JsonSerializationContext context) {
            if (blenderItem == null) return JsonNull.INSTANCE;
            val jsonObject = new JsonObject();

            jsonObject.addProperty("timeCompleted", blenderItem.getTimeCompleted());
            jsonObject.addProperty("itemName", blenderItem.getItemName());
            jsonObject.addProperty("amount", blenderItem.getAmount());

            return jsonObject;
        }

    }

    @GsonSerializer
    public static class Deserializer implements JsonDeserializer<BlenderItem> {

        @Override
        public BlenderItem deserialize(JsonElement json, Type type,
                                       JsonDeserializationContext context) {
            if (!json.isJsonObject()) return null;
            val jsonObject = json.getAsJsonObject();

            val timeCrafted = jsonObject.get("timeCompleted").getAsLong();
            val itemName = jsonObject.get("itemName").getAsString();
            val amount = jsonObject.get("amount").getAsInt();

            return new BlenderItem(timeCrafted, itemName, amount);
        }

    }

}
