package org.matswuuu.structures.blender;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonSerializer;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.Set;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderItem {

    long timeStarted;
    long timeEnd;
    String itemName;
    int amount;

    public BlenderItem(long timeStarted, String itemName, int amount) {
        this.timeStarted = timeStarted;
        this.timeEnd = timeStarted + amount * 1_000 * 60 * 5L;
        this.itemName = itemName;
        this.amount = amount;
    }

    public BlenderItem(String itemName, int amount) {
        this(System.currentTimeMillis(), itemName, amount);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= timeEnd;
    }

    @GsonSerializer
    public static class Serializer implements JsonSerializer<BlenderItem> {

        @Override
        public JsonElement serialize(BlenderItem blenderItem, Type type,
                                     JsonSerializationContext context) {
            if (blenderItem == null) return JsonNull.INSTANCE;
            val jsonObject = new JsonObject();

            jsonObject.addProperty("timeStarted", blenderItem.getTimeStarted());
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
            val jsonObject = new JsonObject();

            val timeStarted = jsonObject.get("timeStarted").getAsLong();
            val itemName = jsonObject.get("itemName").getAsString();
            val amount = jsonObject.get("amount").getAsInt();

            return new BlenderItem(timeStarted, itemName, amount);
        }

    }

}
