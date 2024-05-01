package org.matswuuu.item.base.treat;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.AbstractItem;

import java.lang.reflect.Type;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem implements InventoryItem {

    int bond;

    public Treat(String name, String localizedName, String description, String wordDescription, int bond) {
        super(name, localizedName, description, wordDescription);
        this.bond = bond;
    }

    @GsonDeserializer(clazz = Treat.class, files = {"treat"})
    public static class Deserializer implements JsonDeserializer<Treat> {

        @Override
        public Treat deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val bond = jsonObject.get("bond").getAsInt();

            return new Treat(name, localizedName, description, wordDescription, bond);
        }

    }

}
