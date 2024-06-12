package org.matswuuu.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.PlayerProfileUtil;

import java.util.*;

@UtilityClass
public class Utils {

    private final NavigableMap<Long, String> suffixes = new TreeMap<>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
    }};

    public List<Location> getVolume(Location loc1, Location loc2) {
        val world = loc1.getWorld();

        val topX = Math.max(loc1.getBlockX(), loc2.getBlockX());
        val botX = Math.min(loc1.getBlockX(), loc2.getBlockX());

        val topY = Math.max(loc1.getBlockY(), loc2.getBlockY());
        val botY = Math.min(loc1.getBlockY(), loc2.getBlockY());

        val topZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());
        val botZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());

        val volume = new ArrayList<Location>();
        for (int x = botX; x <= topX; x++)
            for (int y = botY; y <= topY; y++)
                for (int z = botZ; z <= topZ; z++)
                    volume.add(new Location(world, x, y, z));

        return volume;
    }

    public String formatNumber(double v) {
        val value = (long) v;
        if (value < 1_000) return String.valueOf(value);

        val entry = suffixes.floorEntry(value);
        val divideBy = entry.getKey();
        val suffix = entry.getValue();

        val truncated = value / (divideBy / 10);
        val hasDecimal = truncated < 100 && (truncated / 10d) != (truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public List<Block> getRelativeBlocks(Block block, int radius, int amount,
                                         boolean randomX, boolean randomY, boolean randomZ) {
        val blocks = new ArrayList<Block>();
        val r = radius / 2;

        val random = new Random();
        for (int i = 0; i < amount; i++) {
            val x = randomX ? random.nextInt(radius) - r : 0;
            val y = randomY ? random.nextInt(radius) - r : 0;
            val z = randomZ ? random.nextInt(radius) - r : 0;

            blocks.add(block.getRelative(x, y, z));
        }

        return blocks;
    }

    public ItemStack getTexturedItemStack(String key) {
        val itemStack = new ItemStack(Material.CLAY_BALL);
        val nmsItem = CraftItemStack.asNMSCopy(itemStack);

        val tag = nmsItem.getOrCreateTag();
        tag.setString("beeswarm", key.toLowerCase());
        nmsItem.setTag(tag);

        return CraftItemStack.asBukkitCopy(nmsItem);
    }

    @SuppressWarnings("deprecation")
    public ItemStack getTexturedEntityItemStack(String name) {
        val url = "https://storage.c7x.dev/matswuuu/beeswarm/textures/entity/" + name + ".png";

        val texture = new ItemStack(Material.SKULL_ITEM, 1, (short) 1, (byte) SkullType.PLAYER.ordinal());
        val skullMeta = (SkullMeta) texture.getItemMeta();
        skullMeta.setPlayerProfile(PlayerProfileUtil.makeProfileWithSkin(url));
        texture.setItemMeta(skullMeta);

        return texture;
    }

}
