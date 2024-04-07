package org.matswuuu.item.special.cloud;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public final class CloudVial extends AbstractItem implements UsableItem {
    public CloudVial(String name, String localizedName, String description, String wordDescription) {
        super(name, localizedName, description, wordDescription);
    }

    @GsonDeserializer(clazz = CloudVial.class, files = {"cloudVial"})
    public static class Deserializer implements JsonDeserializer<CloudVial> {
        @Override
        public CloudVial deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            return new CloudVial(name, localizedName, description, wordDescription);
        }
    }
}

