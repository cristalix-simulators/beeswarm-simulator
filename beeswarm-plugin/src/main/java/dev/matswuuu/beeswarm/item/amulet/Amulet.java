package dev.matswuuu.beeswarm.item.amulet;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.item.ItemModifier;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractItem implements PassiveAbility {

    String amuletType;
    ItemStack texture;
    Map<Stats, Double> buffs;

    public Amulet(String name, String amuletType, Map<Stats, Double> buffs) {
        super(name);
        this.amuletType = amuletType;
        this.buffs = buffs;
        this.characteristics = buffs.entrySet().stream()
                .map(e -> I18n.of("beeswarm.buff", e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
                .toList();

        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = ItemModifier.modifier()
                .type(Material.CLAY_BALL)
                .nbt(nbt)
                .name(localizedName)
                .addFlags(ItemFlag.values())
                .get();
    }

//    @GsonSerializer
//    public static class Serializer implements JsonSerializer<Amulet>, JsonDeserializer<Amulet> {
//
//        public JsonElement serialize(Amulet amulet, Type type,
//                                     JsonSerializationContext context) {
//            var jsonObject = new JsonObject();
//
//            jsonObject.addProperty("name", amulet.getName());
//            jsonObject.addProperty("localizedName", amulet.getLocalizedName());
//            jsonObject.addProperty("description", amulet.getDescription());
//            jsonObject.addProperty("amuletType", amulet.getAmuletType());
//            jsonObject.add("buffs", GsonUtility.fromBuffsMap(amulet.getBuffs()));
//
//            return jsonObject;
//        }
//
//        public Amulet deserialize(JsonElement json, Type type,
//                                  JsonDeserializationContext context) {
//            var jsonObject = json.getAsJsonObject();
//
//            var name = jsonObject.get("name").getAsString();
//            var localizedName = jsonObject.get("localizedName").getAsString();
//            var description = jsonObject.get("description").getAsString();
//            var amuletType = jsonObject.get("amuletType").getAsString();
//            var buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
//
//            return new Amulet(name, localizedName, description, amuletType, buffs);
//        }
//
//    }

}
