package org.matswuuu.hive.bee.abilities.mark;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import ru.cristalix.core.item.ItemModifier;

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

            val nbt = new NBTTagCompound();
            nbt.setString("beeswarm", name);
            val texture = ItemModifier
                    .modifier(new ItemStack(Material.STONE))
                    .nbt(nbt)
                    .get();

            return new Mark(name, texture, localizedName, duration);
        }
    }
}
