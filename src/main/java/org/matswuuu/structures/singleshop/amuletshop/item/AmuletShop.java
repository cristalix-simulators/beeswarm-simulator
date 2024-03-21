package org.matswuuu.structures.singleshop.amuletshop.item;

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
public final class AmuletShop extends Structure {
    String item;
    String priceItem;
    int amount;
    int index;
    String amuletType;

    public AmuletShop(int[] loc, String item, String priceItem, int amount, int index, String amuletType) {
        super(loc, 1);
        this.item = item;
        this.priceItem = priceItem;
        this.amount = amount;
        this.index = index;
        this.amuletType = amuletType;
    }

    @GsonDeserializer(clazz = AmuletShop.class, files = {"amuletShop"})
    public static class Deserializer implements JsonDeserializer<AmuletShop> {
        @Override
        public AmuletShop deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
            val item = jsonObject.get("item").getAsString();
            val priceItem = jsonObject.get("priceItem").getAsString();
            val amount = jsonObject.get("amount").getAsInt();
            val index = jsonObject.get("index").getAsInt();
            val amuletType = jsonObject.get("amuletType").getAsString();

            return new AmuletShop(loc, item, priceItem, amount, index, amuletType);
        }
    }
}
