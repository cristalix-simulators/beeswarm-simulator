package org.matswuuu.shop;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.shopitem.ShopItem;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Shop {

    String name;
    String localizedName;
    String world;
    int[] loc;
    UUID uuid;
    List<ShopItem> items = new ArrayList<>();

    @GsonDeserializer(clazz = Shop.class, files = {"shop"})
    public static class Deserializer implements JsonDeserializer<Shop> {

        @Override
        public Shop deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val world = jsonObject.get("world").getAsString();
            int[] loc = context.deserialize(
                    jsonObject.get("loc").getAsJsonArray(), int[].class);
            val uuid = UUID.fromString(
                    jsonObject.get("uuid").getAsString());

            return new Shop(name, localizedName, world, loc, uuid);
        }

    }

}
