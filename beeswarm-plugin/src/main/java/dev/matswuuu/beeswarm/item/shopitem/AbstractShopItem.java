package dev.matswuuu.beeswarm.item.shopitem;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagByte;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.nbt.NbtBase;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractShopItem extends AbstractItem implements Equipable {

    @JsonIgnore
    ItemStack texture;
    Map<Stats, Float> buffs;
    Equipment part;

    protected AbstractShopItem(AbstractShopItemBuilder<?, ?> builder) {
        super(builder);
        this.part = builder.part;
        this.buffs = builder.buffs == null ? Map.of() : builder.buffs;
        this.characteristics = ItemUtil.getCharacteristics(buffs, true);

        var material = switch (part) {
            case HAT -> Material.CHAINMAIL_HELMET;
            case BAG -> Material.CHAINMAIL_CHESTPLATE;
            case BELT -> Material.CHAINMAIL_LEGGINGS;
            case BOOTS -> Material.CHAINMAIL_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };

        var nbt = Map.of("Unbreakable", NBTTagByte.createTag((byte) 1));
        this.texture = Utils.getTexturedItemStack(name, nbt);
        texture.setType(material);
        texture.addItemFlags(ItemFlag.values());
    }

}
