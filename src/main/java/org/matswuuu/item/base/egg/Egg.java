package org.matswuuu.item.base.egg;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.boostitem.BoostItem;

import java.lang.reflect.Type;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Egg extends AbstractItem {
    Bee.Rarity rarity;

    public Egg(String name, String localizedName, String description,
               String wordDescription, Bee.Rarity rarity) {
        super(name, localizedName, description, wordDescription);
        this.rarity = rarity;
    }

    @GsonDeserializer(clazz = Egg.class, files = {"egg"})
    public static class Deserializer implements JsonDeserializer<Egg> {
        @Override
        public Egg deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            
            val rarity = Bee.Rarity.valueOf(
                    jsonObject.get("rarity").getAsString());

            return new Egg(name, localizedName, description, wordDescription, rarity);
        }
    }
}
