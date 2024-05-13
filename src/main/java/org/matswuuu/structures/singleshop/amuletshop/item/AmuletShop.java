package org.matswuuu.structures.singleshop.amuletshop.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.Structure;
import ru.cristalix.core.math.V3;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class AmuletShop extends Structure {
    String item;
    String priceItem;
    int amount;

    public AmuletShop(V3 loc, String item, String priceItem, int amount) {
        super("", loc, 5, TimeUnit.SECONDS);
        this.item = item;
        this.priceItem = priceItem;
        this.amount = amount;
    }

//    @GsonDeserializer(clazz = AmuletShop.class, files = {"amuletShop"})
//    public static class Deserializer implements JsonDeserializer<AmuletShop> {
//
//        @Override
//        public AmuletShop deserialize(JsonElement json, Type type,
//                                      JsonDeserializationContext context) {
//            val jsonObject = json.getAsJsonObject();
//
//            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
//            val item = jsonObject.get("item").getAsString();
//            val priceItem = jsonObject.get("priceItem").getAsString();
//            val amount = jsonObject.get("amount").getAsInt();
//
//            return new AmuletShop(loc, item, priceItem, amount);
//        }
//
//    }

}
