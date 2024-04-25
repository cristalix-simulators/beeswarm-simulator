package org.matswuuu.hive.bee.abilities.bomb;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.field.Field;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bomb extends AbstractBoostAbility {

    int pollenAmount;
    int pollenBlocks;
    Field.FlowerColor color;

    private Bomb(String name, ItemStack texture, String localizedName,
                   int pollenAmount, int pollenBlocks, Field.FlowerColor color) {
        super(name, texture, localizedName, AbilityType.POLLEN, 5, 10, new EnumMap<>(Stats.class) {{
            put(Stats.BOMB_POLLEN, 0.25);
        }});
        this.pollenAmount = pollenAmount;
        this.pollenBlocks = pollenBlocks;
        this.color = color;
    }

    @GsonDeserializer(clazz = Bomb.class, files = {"bomb"})
    public static class Deserializer implements JsonDeserializer<Bomb> {

        @Override
        public Bomb deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val pollenAmount = jsonObject.get("pollenAmount").getAsInt();
            val pollenBlocks = jsonObject.get("pollenBlocks").getAsInt();
            val color = Field.FlowerColor.valueOf(
                    jsonObject.get("color").getAsString());

            val texture = Utils.getTexturedItemStack(name);

            return new Bomb(name, texture, localizedName, pollenAmount, pollenBlocks, color);
        }

    }

}
