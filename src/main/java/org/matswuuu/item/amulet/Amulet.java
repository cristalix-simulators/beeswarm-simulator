package org.matswuuu.item.amulet;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.utils.annotations.JsonCache;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.*;

@JsonCache(files = {"moonAmulet", "antAmulet", "kingBeetle", "shellAmulet", "starAmulet"})
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractItem implements PassiveAbility {

    String name;
    String localizedName;
    ItemStack texture;
    Map<Stats, Double> buffs;

    String amuletType;

    public Amulet(String name, String localizedName, String description, String amuletType,
                  Map<Stats, Double> buffs) {
        super(name, localizedName, description);
        this.name = name;
        this.localizedName = localizedName;
        this.buffs = buffs;
        this.amuletType = amuletType;

        val lore = new LinkedList<String>();
        for (val s : buffs.entrySet())
            lore.add(I18n.of(s.getKey().getName(), s.getValue()));

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = ItemModifier.modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .name(localizedName)
                .lore(lore)
                .addFlags(ItemFlag.values())
                .get();
    }

    @GsonSerializer
    public static class Serializer implements JsonSerializer<Amulet> {

        public JsonElement serialize(Amulet amulet, Type type,
                                     JsonSerializationContext context) {
            val jsonObject = new JsonObject();

            jsonObject.addProperty("name", amulet.getName());
            jsonObject.addProperty("localizedName", amulet.getLocalizedName());
            jsonObject.addProperty("description", amulet.getDescription());
            jsonObject.addProperty("amuletType", amulet.getAmuletType());
            jsonObject.add("buffs", GsonUtility.fromBuffsMap(amulet.getBuffs()));

            return jsonObject;
        }

    }

    @GsonSerializer
    public static class Deserializer implements JsonDeserializer<Amulet> {

        public Amulet deserialize(JsonElement json, Type type,
                                       JsonDeserializationContext context) {
            val jsonObject = new JsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val amuletType = jsonObject.get("amuletType").getAsString();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            return new Amulet(name, localizedName, description, amuletType, buffs);
        }

    }

}
