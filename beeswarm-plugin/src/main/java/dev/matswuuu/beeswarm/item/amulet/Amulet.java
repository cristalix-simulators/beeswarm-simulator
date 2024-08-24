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

        this.texture = ItemModifier.modifier(new ItemStack(Material.CLAY_BALL))
                .name(localizedName)
                .nbt(nbt)
                .addFlags(ItemFlag.values())
                .get();
    }

}
