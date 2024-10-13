package dev.matswuuu.beeswarm.item.amulet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.item.Unique;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.springframework.data.annotation.Transient;
import ru.cristalix.core.item.ItemModifier;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractItem implements PassiveAbility, Equipable, Unique {

    String amuletType;
    @Transient
    @JsonIgnore
    ItemStack texture;
    Map<Stats, Float> buffs;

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

}
