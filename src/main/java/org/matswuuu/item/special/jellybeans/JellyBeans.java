package org.matswuuu.item.special.jellybeans;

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
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class JellyBeans extends AbstractItem implements UsableItem {
    int amount;
    Set<Bean> beans;

    public JellyBeans(String name, String localizedName, String description, String wordDescription, int amount, Set<Bean> beans) {
        super(name, localizedName, description, wordDescription);
        this.amount = amount;
        this.beans = beans;
    }

    @GsonDeserializer(clazz = JellyBeans.class, files = {"jellyBeans"})
    public static class Deserializer implements JsonDeserializer<JellyBeans> {
        @Override
        public JellyBeans deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val amount = jsonObject.get("amount").getAsInt();
            val beans = new HashSet<Bean>();
            for (val j : jsonObject.get("beans").getAsJsonArray()) {
                val obj = j.getAsJsonObject();

                val beanName = obj.get("name").getAsString();
                val buffs = GsonUtility.getBuffsMap(obj.get("buffs"));
                val nbt = new NBTTagCompound();
                nbt.setString("beeswarm", beanName);
                val texture = ItemModifier
                        .modifier(new ItemStack(Material.STONE))
                        .nbt(nbt)
                        .get();

                beans.add(new Bean(beanName, texture, buffs));
            }

            return new JellyBeans(name, localizedName, description, wordDescription, amount, beans);
        }
    }
}
