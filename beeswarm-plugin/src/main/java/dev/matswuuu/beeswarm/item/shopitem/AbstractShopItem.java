package dev.matswuuu.beeswarm.item.shopitem;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.shop.base.BaseShopItemData;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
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
        this.buffs = buffs == null ? Map.of() : buffs.entrySet().stream()
                .collect(Collectors.toMap(e -> Stats.valueOf(e.getKey()), Map.Entry::getValue));
        this.part = Equipment.valueOf(part);

        var material = switch (this.part) {
            case HAT -> Material.CHAINMAIL_HELMET;
            case BAG -> Material.CHAINMAIL_CHESTPLATE;
            case BELT -> Material.CHAINMAIL_LEGGINGS;
            case BOOTS -> Material.CHAINMAIL_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };

        var lore = new ArrayList<String>();
        for (var s : this.buffs.entrySet())
            lore.add(I18n.of(s.getKey().getName(), s.getValue()));

        var nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.texture = Utils.getTexturedItemStack(name);
        texture.setType(material);
        texture.addItemFlags(ItemFlag.values());

        var itemMeta = texture.getItemMeta();
        itemMeta.setDisplayName(localizedName);
        itemMeta.setLore(lore);
        texture.setItemMeta(itemMeta);

        baseShopItemData = new BaseShopItemData(name, texture, price, shopCost, 1);
    }

}
