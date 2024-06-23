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
import org.matswuuu.utils.Utils;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.util.LinkedList;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractShopItem extends AbstractItem {

    String shop;
    ItemStack texture;
    long price;
    Map<String, Integer> shopCost;
    Map<Stats, Double> buffs;
    Equipment part;

    BaseShopItemData baseShopItemData;

    public AbstractShopItem(String name, String localizedName, String description, String shop,
                            long price, Map<String, Integer> shopCost, Map<String, Double> buffs,
                            String part) {
        super(name, localizedName, description);
        this.shop = shop;
        this.price = price;
        this.shopCost = shopCost;
        this.buffs = buffs.entrySet().stream()
                .collect(Collectors.toMap(e -> Stats.valueOf(e.getKey()), Map.Entry::getValue));
        this.part = Equipment.valueOf(part);

        val material = switch (this.part) {
            case HAT -> Material.CHAINMAIL_HELMET;
            case BAG -> Material.CHAINMAIL_CHESTPLATE;
            case BELT -> Material.CHAINMAIL_LEGGINGS;
            case BOOTS -> Material.CHAINMAIL_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };

        val lore = new LinkedList<String>();
        for (val s : this.buffs.entrySet())
            lore.add(I18n.of(s.getKey().getName(), s.getValue()));

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = Utils.getTexturedItemStack(name);
        texture.setType(material);
        texture.addItemFlags(ItemFlag.values());

        val itemMeta = texture.getItemMeta();
        itemMeta.setDisplayName(localizedName);
        itemMeta.setLore(lore);
        texture.setItemMeta(itemMeta);

        baseShopItemData = new BaseShopItemData(name, texture, price, shopCost, 1);
    }

}
