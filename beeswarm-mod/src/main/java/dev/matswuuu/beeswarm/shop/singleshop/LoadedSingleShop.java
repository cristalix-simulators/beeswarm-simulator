package dev.matswuuu.beeswarm.shop.singleshop;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class LoadedSingleShop extends PreLoadedSingleShop {

    String localizedName;
    ItemStack itemStack;
    List<Integer> amounts;
    Map<String, Integer> itemCost;

    @NonFinal
    long honeyCost;

    public LoadedSingleShop(PreLoadedSingleShop preLoadedSingleShop, String localizedName, ItemStack itemStack,
                            int[] amounts, Map<String, Integer> itemCost, long honeyCost) {
        super(preLoadedSingleShop.getName(), preLoadedSingleShop.getAabb());
        this.localizedName = localizedName;
        this.itemStack = itemStack;
        this.amounts = Arrays.stream(amounts).boxed().collect(Collectors.toList());
        this.itemCost = itemCost;
        this.honeyCost = honeyCost;
    }

    public void open() {
//        new SingleShopScreen(this).open();
    }

}
