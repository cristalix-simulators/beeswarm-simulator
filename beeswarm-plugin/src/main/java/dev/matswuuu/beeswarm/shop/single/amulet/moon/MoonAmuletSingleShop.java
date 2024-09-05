package dev.matswuuu.beeswarm.shop.single.amulet.moon;

import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MoonAmuletSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    String amulet = "moon-amulet";
    Map<String, Integer> itemCost = new HashMap<>(){{
        put("moon-charm", 100);
    }};

    @Override
    public AbstractShopItemData getItem(String itemName) {
        return null;
    }
}
