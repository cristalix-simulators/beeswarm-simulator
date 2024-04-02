package org.matswuuu.hive.bee.abilities.bomb;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.Map;

public class Bomb extends AbstractBoostAbility {
    protected Bomb(String name, ItemStack texture, String localizedName, AbilityType type,
                   double duration, int max, Map<Stats, Double> buffs) {
        super(name, texture, localizedName, type, duration, max, buffs);
    }

    @GsonDeserializer(clazz = Bomb.class, files = {"bomb"})
    public static class Deserializer implements JsonDeserializer<Bomb> {
        @Override
        public Bomb deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val abilityType = AbilityType.valueOf(
                    jsonObject.get("type").getAsString());
            val duration = jsonObject.get("duration").getAsDouble();
            val max = jsonObject.get("max").getAsInt();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            val nbt = new NBTTagCompound();
            nbt.setString("beeswarm", name);
            val texture = ItemModifier
                    .modifier(new ItemStack(Material.STONE))
                    .nbt(nbt)
                    .get();

            return new Bomb(name, texture, localizedName, abilityType, duration, max, buffs);
        }
    }
}
