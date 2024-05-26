package org.matswuuu.item.shopitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.shop.base.BaseShopItemData;
import org.matswuuu.user.Equipment;
import org.matswuuu.user.Stats;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.util.LinkedList;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractShopItem extends AbstractItem {

    String shop;
    ItemStack itemStack;
    long price;
    Map<String, Integer> shopCost;
    Map<Stats, Double> buffs;
    Equipment part;

    BaseShopItemData baseShopItemData;

    public AbstractShopItem(String name, String localizedName, String description, String shop,
                            long price, Map<String, Integer> shopCost, Map<Stats, Double> buffs,
                            Equipment part) {
        super(name, localizedName, description);
        this.shop = shop;
        this.price = price;
        this.shopCost = shopCost;
        this.buffs = buffs;
        this.part = part;

        val material = switch (part) {
            case HAT -> Material.LEATHER_HELMET;
            case BAG -> Material.LEATHER_CHESTPLATE;
            case BELT -> Material.LEATHER_LEGGINGS;
            case BOOTS -> Material.LEATHER_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };

        val lore = new LinkedList<String>();
        for (val s : buffs.entrySet())
            lore.add(I18n.of(s.getKey().getName(), s.getValue()));

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.itemStack = ItemModifier.modifier(new ItemStack(material))
                .nbt(nbt)
                .name(localizedName)
                .lore(lore)
                .addFlags(ItemFlag.values())
                .get();

        baseShopItemData = new BaseShopItemData(name, itemStack, price, shopCost);
    }

}
