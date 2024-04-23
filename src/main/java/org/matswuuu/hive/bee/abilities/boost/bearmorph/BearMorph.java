package org.matswuuu.hive.bee.abilities.boost.bearmorph;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.hive.bee.abilities.boost.BoostAbility;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Map;

public class BearMorph extends BoostAbility {

    private BearMorph(String name, ItemStack texture, String localizedName,
                        double duration, int max, Map<Stats, Double> buffs) {
        super(name, texture, localizedName, AbilityType.POLLEN, duration, max, buffs);
    }

    @GsonDeserializer(clazz = BoostAbility.class, files = {"bearMorph"})
    public static class Deserializer implements JsonDeserializer<BearMorph> {

        public BearMorph deserialize(JsonElement json, Type type,
                                        JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val duration = jsonObject.get("duration").getAsDouble();
            val max = jsonObject.get("max").getAsInt();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            val texture = Utils.getTexturedItemStack(name);

            return new BearMorph(name, texture, localizedName, duration, max, buffs);
        }
    }

}
