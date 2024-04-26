package org.matswuuu.structures.singleshop.amuletshop.bee;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class StarAmuletShop extends Structure {

    String item;
    int giftedBeesRequired;

    public StarAmuletShop(int[] loc, String item, int giftedBeesRequired) {
        super(loc, 5, TimeUnit.SECONDS);
        this.item = item;
        this.giftedBeesRequired = giftedBeesRequired;
    }

    @GsonDeserializer(clazz = StarAmuletShop.class, files = {"starAmuletShop"})
    public static class Deserializer implements JsonDeserializer<StarAmuletShop> {

        @Override
        public StarAmuletShop deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
            val item = jsonObject.get("item").getAsString();
            val giftedBeesRequired = jsonObject.get("giftedBeesRequired").getAsInt();

            return new StarAmuletShop(loc, item, giftedBeesRequired);
        }

    }
}

