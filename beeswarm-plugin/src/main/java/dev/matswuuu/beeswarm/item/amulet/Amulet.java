package dev.matswuuu.beeswarm.item.amulet;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.item.ItemModifier;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractItem implements PassiveAbility {

    String amuletType;
    ItemStack texture;
    Map<Stats, Double> buffs;

    public Amulet(AmuletBuilder<?, ?> builder) {
        super(builder);
        this.amuletType = builder.amuletType;
        this.buffs = builder.buffs;

        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = ItemModifier.modifier(new ItemStack(Material.CLAY_BALL))
                .name(localizedName)
                .nbt(nbt)
                .addFlags(ItemFlag.values())
                .get();
    }

    public static abstract class AmuletBuilder<C extends Amulet, B extends AmuletBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B buffs(Map<Stats, Double> buffs) {
            this.buffs = buffs;
            super.characteristics(ItemUtil.getCharacteristics(buffs, true));
            return self();
        }

    }


}
