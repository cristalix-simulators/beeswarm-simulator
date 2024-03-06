package org.matswuuu.item.craftable;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.base.egg.Egg;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItem extends AbstractItem {
    Map<AbstractItem, Integer> cost;

    public CraftableItem(String name, String localizedName, String description, String wordDescription,
                         Map<AbstractItem, Integer> cost) {
        super(name, localizedName, description, wordDescription);
        this.cost = cost;
    }
}
