package org.matswuuu.hive.bee.abilities.goo;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public class Glob extends AbstractAbility {

    public Glob(String name, String localizedName) {
        super(name, localizedName, AbilityType.POLLEN, 0);
    }

    @GsonDeserializer(clazz = Glob.class, files = {"glob"})
    public static class Deserializer implements JsonDeserializer<Glob> {

        @Override
        public Glob deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();

            return new Glob(name, localizedName);
        }

    }

}
