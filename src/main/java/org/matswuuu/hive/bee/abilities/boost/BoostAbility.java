package org.matswuuu.hive.bee.abilities.boost;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

public class BoostAbility extends AbstractBoostAbility {

    protected BoostAbility(String name, ItemStack texture, String localizedName, AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name, texture, localizedName, type, duration, max, buffs);
    }

    @GsonDeserializer(clazz = BoostAbility.class, files = {"boost"})
    public static class Deserializer implements JsonDeserializer<BoostAbility> {
        public BoostAbility deserialize(JsonElement json, Type type,
                                        JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val abilityType = AbilityType.valueOf(
                    jsonObject.get("type").getAsString());
            val duration = jsonObject.get("duration").getAsDouble();
            val max = jsonObject.get("max").getAsInt();
            Map<Stats, Double> buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            val nbt = new NBTTagCompound();
            nbt.setString("beeswarm", name);
            val texture = ItemModifier
                    .modifier(new ItemStack(Material.STONE))
                    .nbt(nbt)
                    .get();

            return new BoostAbility(name, texture, localizedName, abilityType, duration, max, buffs);
        }
    }
}

