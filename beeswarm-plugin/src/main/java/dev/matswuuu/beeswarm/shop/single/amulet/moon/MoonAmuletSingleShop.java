package dev.matswuuu.beeswarm.shop.single.amulet.moon;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MoonAmuletSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    String amulet = "moon-amulet";
    Map<String, Integer> itemCost = new HashMap<>(){{
        put("moon-charm", 100);
    }};

    public MoonAmuletSingleShop(String name, Location location, ItemStack itemStack,
                                int beesRequired) {
        super(name, location, beesRequired);
        this.itemStack = itemStack;
    }

}
