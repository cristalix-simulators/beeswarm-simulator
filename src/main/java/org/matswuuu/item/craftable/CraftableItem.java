package org.matswuuu.item.craftable;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.AbstractItem;

import java.lang.reflect.Type;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItem extends AbstractItem implements InventoryItem {

    Map<String, Integer> cost;

    public CraftableItem(String name, String localizedName, String description, String wordDescription,
                         Map<String, Integer> cost) {
        super(name, localizedName, description, wordDescription);
        this.cost = cost;
    }

    @GsonDeserializer(clazz = CraftableItem.class, files = {"craftableItem"})
    public static class Deserializer implements JsonDeserializer<CraftableItem> {
        
        @Override
        public CraftableItem deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

            return new CraftableItem(name, localizedName, description, wordDescription, cost);
        }

    }

}
