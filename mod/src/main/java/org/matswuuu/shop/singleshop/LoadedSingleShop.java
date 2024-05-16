package org.matswuuu.shop.singleshop;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class LoadedSingleShop extends PreLoadedSingleShop {

    String localizedName;
    ItemStack itemStack;
    List<Integer> amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    SingleShopScreen screen;

    public LoadedSingleShop(PreLoadedSingleShop preLoadedSingleShop, String localizedName, ItemStack itemStack,
                            int[] amounts, long honeyCost, Map<String, Integer> itemCost) {
        super(preLoadedSingleShop.getName(), preLoadedSingleShop.getAabb());
        this.localizedName = localizedName;
        this.itemStack = itemStack;
        this.amounts = Arrays.stream(amounts).boxed().collect(Collectors.toList());
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.screen = new SingleShopScreen(this);
    }

}
