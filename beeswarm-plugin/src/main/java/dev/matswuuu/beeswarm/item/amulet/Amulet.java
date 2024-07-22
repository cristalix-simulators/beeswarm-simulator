package dev.matswuuu.beeswarm.item.amulet;

import com.google.gson.*;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.GsonUtility;
import dev.matswuuu.beeswarm.utils.annotations.GsonSerializer;
import dev.matswuuu.beeswarm.utils.annotations.JsonCache;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.springframework.data.mongodb.core.mapping.Field;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.lang.reflect.Type;
import java.util.*;

@JsonCache(files = {"moonAmulet", "antAmulet", "kingBeetle", "shellAmulet", "starAmulet"})
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractItem implements PassiveAbility {

    @Field("amulet_name")
    String name;
    @Field("amulet_localizedName")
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

        var lore = new LinkedList<String>();
        for (var s : buffs.entrySet())
            lore.add(I18n.of(s.getKey().getName(), s.getValue()));

        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = ItemModifier.modifier(new ItemStack(Material.CLAY_BALL))
                .nbt(nbt)
                .name(localizedName)
                .lore(lore)
                .addFlags(ItemFlag.values())
                .get();
    }

    @GsonSerializer
    public static class Serializer implements JsonSerializer<Amulet>, JsonDeserializer<Amulet> {

        public JsonElement serialize(Amulet amulet, Type type,
                                     JsonSerializationContext context) {
            var jsonObject = new JsonObject();

            jsonObject.addProperty("name", amulet.getName());
            jsonObject.addProperty("localizedName", amulet.getLocalizedName());
            jsonObject.addProperty("description", amulet.getDescription());
            jsonObject.addProperty("amuletType", amulet.getAmuletType());
            jsonObject.add("buffs", GsonUtility.fromBuffsMap(amulet.getBuffs()));

            return jsonObject;
        }

        public Amulet deserialize(JsonElement json, Type type,
                                  JsonDeserializationContext context) {
            var jsonObject = json.getAsJsonObject();

            var name = jsonObject.get("name").getAsString();
            var localizedName = jsonObject.get("localizedName").getAsString();
            var description = jsonObject.get("description").getAsString();
            var amuletType = jsonObject.get("amuletType").getAsString();
            var buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            return new Amulet(name, localizedName, description, amuletType, buffs);
        }

    }

}
