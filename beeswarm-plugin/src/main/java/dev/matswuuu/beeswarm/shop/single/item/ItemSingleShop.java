package dev.matswuuu.beeswarm.shop.single.item;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemSingleShop extends AbstractSingleShop {

    String itemName;
    List<Integer> amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    int limit;

    public ItemSingleShop(String name, String localizedName, Location location, int beesRequired,
                          String itemName, List<Integer> amounts, long honeyCost,
                          Map<String, Integer> itemCost, int limit) {
        super(name, localizedName, location, beesRequired);
        this.itemName = itemName;
        this.amounts = amounts;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.limit = limit;
    }

}
