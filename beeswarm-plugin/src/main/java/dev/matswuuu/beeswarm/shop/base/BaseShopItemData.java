package dev.matswuuu.beeswarm.shop.base;

import org.bukkit.inventory.ItemStack;

import java.util.Map;

public record BaseShopItemData(String item,
                               ItemStack itemStack,
                               long price,
                               Map<String, Integer> shopCost,
                               int limit) {
}
