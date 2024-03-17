package org.matswuuu.structures.singleshop;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.converter.InstantConverter;

import java.lang.reflect.Type;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SingleShop extends Structure {
    String item;
    String priceItem;
    int amount;
    boolean multiple;

    public SingleShop(int[] loc, String item, String priceItem, int amount, boolean multiple) {
        super(loc, 1);
        this.item = item;
        this.priceItem = priceItem;
        this.amount = amount;
        this.multiple = multiple;
    }

    @GsonDeserializer(clazz = SingleShop.class, files = {"singleShop"})
    public static class Deserializer implements JsonDeserializer<SingleShop> {
        @Override
        public SingleShop deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
            val item = jsonObject.get("item").getAsString();
            val priceItem = jsonObject.get("priceItem").getAsString();
            val amount = jsonObject.get("amount").getAsInt();
            val multiple = jsonObject.get("multiple").getAsBoolean();

            return new SingleShop(loc, item, priceItem, amount, multiple);
        }
    }
}
