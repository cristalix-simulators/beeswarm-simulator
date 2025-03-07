package dev.matswuuu.beeswarm.item.shopitem;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.Equipable;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractShopItem extends AbstractItem implements Equipable {

    @JsonIgnore
    ItemStack texture;
    Map<String, Float> buffs;
    Equipment part;

    protected AbstractShopItem(AbstractShopItemBuilder<?, ?> builder) {
        super(builder);
        this.part = builder.part;
        this.buffs = builder.buffs == null ? Map.of() : builder.buffs;

        this.texture = Utils.getTexturedItemStack(name);
        texture.setUnbreakable(true);
        texture.setType(part.getMaterial());
        texture.addItemFlags(ItemFlag.values());
    }

    @Override
    public int getItemId() {
        return part.getMaterial().id;
    }

    @Override
    public String getTextureValue() {
        return name;
    }

}
