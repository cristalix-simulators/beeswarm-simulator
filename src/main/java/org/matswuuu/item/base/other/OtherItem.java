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

}
