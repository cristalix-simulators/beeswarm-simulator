package org.matswuuu.item.base.other;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;

public class OtherItem extends AbstractItem implements InventoryItem {

    public OtherItem(String name, String localizedName, String description) {
        super(name, localizedName, description);
    }

    @GsonSerializer(clazz = OtherItem.class)
    public static class Deserializer implements JsonDeserializer<OtherItem> {

        @Override
        public OtherItem deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();

            return new OtherItem(name, localizedName, description);
        }

    }

}
