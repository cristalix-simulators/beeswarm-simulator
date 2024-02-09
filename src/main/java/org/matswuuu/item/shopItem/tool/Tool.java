package org.matswuuu.item.shopItem.tool;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.field.Field;
import org.matswuuu.item.Item;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.Shop;
import org.matswuuu.utils.Utils;
import org.matswuuu.item.shopItem.ShopItem;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Getter
public enum Tool implements ShopItem {
    SCOOPER("Лопата", Shop.NOOB_SHOP, 0, 2, 2, Tool::line, 800),
    RAKE("Грабли", Shop.NOOB_SHOP, 800, 3, 2, Tool::line, 700),
    CLIPPERS("Маленькие ножницы", Shop.NOOB_SHOP, 2_200, 1, 9, Tool::line, 600),
    MAGNET("Магнит", Shop.NOOB_SHOP, 5_500, 9, 2, Tool::surround, 800),
    VACUUM("Пылесос", Shop.NOOB_SHOP, 14_000, 13, 2, Tool::surround, 800),
    ;

    private final String name;
    private final Shop shop;
    private final long price;
    private final int patches;
    private final int pollen;
    private final Pattern pattern;
    private final int cooldown; // microseconds

    private final ItemStack itemStack;
    private final String[] description;

    private HashMap<Item, Integer> cost = new HashMap<>();

    Tool(String name, Shop shop, long price, int patches, int pollen,
         Pattern pattern, int cooldown) {
        this.name = name;
        this.shop = shop;
        this.price = price;
        this.patches = patches;
        this.pollen = pollen;
        this.pattern = pattern;
        this.cooldown = cooldown;

        description = new String[]{
            "§7Блоков: §c" + patches,
            "§7Пыльцы за блок: §c" + pollen
        };

        HashMap<String, String> stringTags = new HashMap<String, String>(){{
            put("beeswarm", name().toLowerCase());
        }};

        itemStack = ItemBuilder.builder()
                .material(Material.WOOD_SPADE)
                .name("§6§l" + name)
                .localizedName(name())
                .lore(description)
                .unbreakable(true)
                .stringTags(stringTags)
                .build()
                .toItemStack();

        shop.getItems().add(this);
    }

    @Override
    public void equip(User user) {
        user.getEquipment().put(User.Equipment.TOOL, this);
        user.getPlayer().getInventory().setItem(0, itemStack);

        new ModTransfer()
                .writeInt(cooldown)
                .send("beeswarm:update_cd", user.getPlayer());
    }

    @Override
    public void unequip(User user) {}

    @Override
    public void buy(User user) {
        ShopItem.super.buy(user);
    }

    public void dig(User user) {
        Player player = user.getPlayer();

        pattern.getBlocks(patches, player).forEach(l -> {
            Field.getBlock(l.getBlock()).decrease();
        });
    }

    private static List<Location> line(int patches, Player player) {
        int yaw = (int) player.getEyeLocation().getYaw() + 45;

        if (yaw < 0) yaw += 360;
        else if (yaw > 360) yaw -= 360;

        int dir = yaw / 90;
        BlockFace face = null;

        switch (dir) {
            case 0:
                face = BlockFace.SOUTH;
                break;
            case 1:
                face = BlockFace.WEST;
                break;
            case 2:
                face = BlockFace.NORTH;
                break;
            case 3:
                face = BlockFace.EAST;
                break;
        }

        Block mid = player.getLocation().getBlock();

        List<Location> locs = new ArrayList<>();
        for (int i = 0; i < patches; i++) {
            Location l = mid.getRelative(face, i).getLocation();
            l.add(0, -1, 0);
            locs.add(l);
        }

        return locs;
    }

    private static List<Location> surround(int patches, Player player) {
        double diameter = Math.sqrt(patches);
        int radius = ((int) diameter - 1) / 2;

        Block mid = player.getLocation().getBlock();
        Location loc1 = mid.getRelative(radius,-1, radius).getLocation();
        Location loc2 = mid.getRelative(-radius,-1, -radius).getLocation();

        List<Location> locs = Utils.getVolume(loc1, loc2);

        if (diameter - Math.floor(diameter) > 0) {
            radius += 1;

            locs.add(mid.getRelative(radius,-1, 0).getLocation());
            locs.add(mid.getRelative(-radius,-1, 0).getLocation());
            locs.add(mid.getRelative(0,-1, radius).getLocation());
            locs.add(mid.getRelative(0,-1, -radius).getLocation());
        }

        return locs;
    }

    @FunctionalInterface
    private interface Pattern {
        List<Location> getBlocks(int patches, Player player);
    }
}
