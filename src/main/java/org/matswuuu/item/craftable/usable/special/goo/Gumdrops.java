package org.matswuuu.item.craftable.usable.special.goo;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public class Gumdrops extends AbstractItem implements RepeatableUsableItem {
    public Gumdrops(String name, String localizedName, String description, String wordDescription) {
        super(name, localizedName, description, wordDescription);
    }

    @GsonDeserializer(clazz = Gumdrops.class, files = {"gumdrops"})
    public static class Deserializer implements JsonDeserializer<Gumdrops> {
        @Override
        public Gumdrops deserialize(JsonElement json, Type type,
                                          JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            return new Gumdrops(name, localizedName, description, wordDescription);
        }
    }
}
