package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;

public class TokenLink extends AbstractAbility {

    public TokenLink(String name, ItemStack texture, String localizedName) {
        super(name, texture, localizedName, AbilityType.POLLEN, 0);
    }

    @GsonDeserializer(clazz = TokenLink.class, files = {"tokenLink"})
    public static class Deserializer implements JsonDeserializer<TokenLink> {

        @Override
        public TokenLink deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();

            val texture = Utils.getTexturedItemStack(name);

            return new TokenLink(name, texture, localizedName);
        }
    }

}
