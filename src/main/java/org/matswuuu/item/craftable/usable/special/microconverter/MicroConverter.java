package org.matswuuu.item.craftable.usable.special.microconverter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public class MicroConverter extends AbstractItem implements UsableItem {
    public MicroConverter(String name, String localizedName, String description, String wordDescription) {
        super(name, localizedName, description, wordDescription);
    }

    @GsonDeserializer(clazz = MicroConverter.class, files = {"microConverter"})
    public static class Deserializer implements JsonDeserializer<MicroConverter> {
        @Override
        public MicroConverter deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            return new MicroConverter(name, localizedName, description, wordDescription);
        }
    }
}
