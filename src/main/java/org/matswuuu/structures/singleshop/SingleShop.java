package org.matswuuu.structures.singleshop;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SingleShop extends Structure {

    String name;
    String title;
    String description;
    String imageUrl;
    long honeyCost;
    Map<String, Integer> itemCost;

    public SingleShop(int[] loc, String name, String title, String description, String imageUrl, long honeyCost, Map<String, Integer> itemCost) {
        super(loc, 5, TimeUnit.SECONDS);
        this.name = name;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
    }

    @GsonDeserializer(clazz = SingleShop.class, files = {"singleShop"})
    public static class Deserializer implements JsonDeserializer<SingleShop> {

        @Override
        public SingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
            val name = jsonObject.get("name").getAsString();
            val title = jsonObject.get("title").getAsString();
            val description = jsonObject.get("description").getAsString();
            val imageUrl = jsonObject.get("imageUrl").getAsString();
            val honeyCost = jsonObject.get("honeyCost").getAsLong();
            val itemCost = GsonUtility.getItemMap(jsonObject.get("itemCost"));

            return new SingleShop(loc, name, title, description, imageUrl, honeyCost, itemCost);
        }

    }

}
