package org.matswuuu.item.base.treat;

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

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem {
    int bond;

    public Treat(String name, String localizedName, String description, String wordDescription, int bond) {
        super(name, localizedName, description, wordDescription);
        this.bond = bond;
    }
}
