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
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.item.AbstractItem;

import java.lang.reflect.Type;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItem extends AbstractItem implements InventoryItem {

    Map<String, Integer> cost;

    public CraftableItem(String name, String localizedName, String description, Map<String, Integer> cost) {
        super(name, localizedName, description);
        this.cost = cost;
    }

}
