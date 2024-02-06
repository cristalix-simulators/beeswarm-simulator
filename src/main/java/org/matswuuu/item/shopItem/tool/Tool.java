package org.matswuuu.item.shopItem.tool;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.Item;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.Shop;
import org.matswuuu.utils.Utils;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.List;

@Getter
public enum Tool implements ShopItem {
    SCOOPER("Лопата", Shop.NOOB_SHOP, 0L, 2, 2, Tool::line);

    private final String name;
    private final Shop shop;
    private final long price;
    private final int patches;
    private final int pollen;
    private final Pattern pattern;

    private final ItemStack itemStack;
    private final String[] description;

    private HashMap<Item, Integer> cost = new HashMap<>();

    Tool(String name, Shop shop, long price, int patches, int pollen, Pattern pattern) {
        this.name = name;
        this.shop = shop;
        this.price = price;
        this.patches = patches;
        this.pollen = pollen;
        this.pattern = pattern;

        description = new String[]{
            "§7Блоков: §c" + patches,
            "§7Пыльцы за блок: §c" + pollen
        };

        String[] destroyBlocks = new String[]{"wool"};
        HashMap<String, String> stringTags = new HashMap<String, String>(){{
            put("beeswarm", name().toLowerCase());
        }};

        itemStack = ItemBuilder.builder()
                .material(Material.WOOD_SPADE)
                .name("§6§l" + name)
                .localizedName(name())
                .lore(description)
                .unbreakable(true)
                .destroyBlocks(destroyBlocks)
                .stringTags(stringTags)
                .build()
                .toItemStack();

        shop.getItems().add(this);
    }

    @Override
    public void equip(User user) {
        user.getEquipment().put(User.Equipment.TOOL, this);
        user.getPlayer().getInventory().setItem(0, itemStack);
    }

    @Override
    public void unequip(User user) {}

    @Override
    public void buy(User user) {
        ShopItem.super.buy(user);
    }

    public void dig(User user, Block block) {
        Player player = user.getPlayer();

        pattern.getBlocks(patches, player, block).forEach(b -> {

        });
    }

    private static List<Location> line(int patches, Player player, Block block) {
        return Utils.getVolume(block.getLocation(), player.getLocation());
    }

    @FunctionalInterface
    private interface Pattern {
        List<Location> getBlocks(int patches, Player player, Block block);
    }
}
