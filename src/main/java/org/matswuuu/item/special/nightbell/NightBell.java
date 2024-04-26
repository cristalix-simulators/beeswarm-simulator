package org.matswuuu.item.special.nightbell;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public final class NightBell extends AbstractItem implements UsableItem {

    public NightBell(String name, String localizedName, String description, String wordDescription) {
        super(name, localizedName, description, wordDescription);
    }

    @GsonDeserializer(clazz = NightBell.class, files = {"nightBell"})
    public static class Deserializer implements JsonDeserializer<NightBell> {

        @Override
        public NightBell deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            return new NightBell(name, localizedName, description, wordDescription);
        }

    }

}
