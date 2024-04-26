package org.matswuuu.hive.bee.abilities.mark;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractAbility;

import java.lang.reflect.Type;

public class Mark extends AbstractAbility {

    public Mark(String name, ItemStack texture, String localizedName, double duration) {
        super(name, texture, localizedName, AbilityType.POLLEN, duration);
    }

    @GsonDeserializer(clazz = Mark.class, files = {"mark"})
    public static class Deserializer implements JsonDeserializer<Mark> {
        @Override
        public Mark deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val duration = jsonObject.get("duration").getAsDouble();

            val texture = Utils.getTexturedItemStack(name);

            return new Mark(name, texture, localizedName, duration);
        }
    }
}
