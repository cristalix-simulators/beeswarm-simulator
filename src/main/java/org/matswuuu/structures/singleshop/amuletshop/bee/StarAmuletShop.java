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

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class StarAmuletShop extends Structure {
    String item;
    int giftedBeesRequired;
    int index;
    String amuletType;

    public StarAmuletShop(int[] loc, String item, int giftedBeesRequired, int index, String amuletType) {
        super(loc, 1);
        this.item = item;
        this.giftedBeesRequired = giftedBeesRequired;
        this.index = index;
        this.amuletType = amuletType;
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
            val index = jsonObject.get("index").getAsInt();
            val amuletType = jsonObject.get("amuletType").getAsString();

            return new StarAmuletShop(loc, item, giftedBeesRequired, index, amuletType);
        }
    }
}
