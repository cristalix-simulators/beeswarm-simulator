package dev.matswuuu.beeswarm.item.shopitem;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractShopItem extends AbstractItem {

    @JsonIgnore
    ItemStack texture;
    @Builder.Default
    Map<Stats, Double> buffs = Map.of();
    Equipment part;

    protected AbstractShopItem(AbstractShopItemBuilder<?, ?> builder) {
        super(builder);
        this.part = builder.part;
        this.buffs = builder.buffs$set ? builder.buffs$value : $default$buffs();
        this.characteristics = ItemUtil.getCharacteristics(buffs, true);

        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        var material = switch (part) {
            case HAT -> Material.CHAINMAIL_HELMET;
            case BAG -> Material.CHAINMAIL_CHESTPLATE;
            case BELT -> Material.CHAINMAIL_LEGGINGS;
            case BOOTS -> Material.CHAINMAIL_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };
        this.texture = Utils.getTexturedItemStack(name);
        texture.setType(material);
        texture.addItemFlags(ItemFlag.values());
    }

}
