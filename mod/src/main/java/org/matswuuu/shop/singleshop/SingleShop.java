package org.matswuuu.shop.singleshop;

import com.google.common.collect.Lists;
import com.google.common.primitives.Ints;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShop {

    String name;
    String localizedName;
    ItemStack itemStack;
    List<Integer> amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    AxisAlignedBB aabb;
    SingleShopScreen screen;

    public SingleShop(String name, String localizedName, ItemStack itemStack, int[] amounts, long honeyCost,
                      Map<String, Integer> itemCost, AxisAlignedBB aabb) {
        this.name = name;
        this.localizedName = localizedName;
        this.itemStack = itemStack;
        this.amounts = Arrays.stream(amounts).boxed().collect(Collectors.toList());;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.aabb = aabb;
        this.screen = new SingleShopScreen(this);
    }
}
