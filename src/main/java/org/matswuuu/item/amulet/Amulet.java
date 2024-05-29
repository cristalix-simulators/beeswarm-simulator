package org.matswuuu.item.amulet;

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
import org.matswuuu.user.Stats;
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.utils.annotations.JsonCache;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.util.*;

@JsonCache(type = Amulet.class, files = {"moonAmulet", "antAmulet", "kingBeetle", "shellAmulet", "starAmulet"})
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

}
