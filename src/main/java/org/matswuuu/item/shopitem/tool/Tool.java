package org.matswuuu.item.shopitem.tool;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;


import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends ShopItem {
    int patches;
    int pollen;
    Pattern pattern;
    double cooldown;

    ItemStack itemStack;

    public Tool(String name, String localizedName, String description, String wordDescription,
                String shop, long price, int[] loc, Map<String, Integer> shopCost,
                Map<Stats, Double> stats, int patches, int pollen, Pattern pattern, double cooldown) {
        super(name, localizedName, description, wordDescription, shop, price, loc, shopCost, stats, User.Equipment.TOOL);
        this.patches = patches;
        this.pollen = pollen;
        this.pattern = pattern;
        this.cooldown = cooldown;

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);
        itemStack = ItemModifier
                .modifier(new ItemStack(Material.WOOD_SPADE))
                .nbt(nbt)
                .get();
    }

    @GsonDeserializer(clazz = Tool.class, files = {"tool"})
    public static class Deserializer implements JsonDeserializer<Tool> {
        @Override
        public Tool deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val price = jsonObject.get("price").getAsLong();
            val shop = jsonObject.get("shop").getAsString();

            val patches = jsonObject.get("patches").getAsInt();
            val pollen = jsonObject.get("pollen").getAsInt();
            val cooldown = jsonObject.get("cooldown").getAsDouble();
            val pattern = Pattern.PatternEnum.valueOf(
                    jsonObject.get("pattern").getAsString()).getPattern();
            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            Map<Stats, Double> buffs = GsonUtility.getGson(jsonObject.get("buffs"),
                    new TypeToken<EnumMap<Stats, Double>>(){}.getType());
            if (buffs == null) buffs = new EnumMap<>(Stats.class);

            Map<String, Integer> shopCost = GsonUtility.getGson(jsonObject.get("shopCost"),
                    new TypeToken<Map<String, Integer>>(){}.getType());
            if (shopCost == null) shopCost = new HashMap<>();

            return new Tool(name, localizedName, description, wordDescription,
                    shop, price, loc, shopCost, buffs, patches, pollen, pattern, cooldown);
        }
    }
}
