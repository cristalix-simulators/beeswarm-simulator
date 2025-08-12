package dev.matswuuu.beeswarm.utils;

import gg.cristalix.wada.util.PlayerProfileUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.NBTBase;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.text.DecimalFormat;
import java.util.*;

@UtilityClass
public class Utils {

    private final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private final NavigableMap<Long, String> suffixes = new TreeMap<>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
        put(1_000_000_000_000_000L, "Q");
    }};

    public List<Location> getVolume(Location loc1, Location loc2) {
        var world = loc1.getWorld();

        var topX = Math.max(loc1.getBlockX(), loc2.getBlockX());
        var botX = Math.min(loc1.getBlockX(), loc2.getBlockX());

        var topY = Math.max(loc1.getBlockY(), loc2.getBlockY());
        var botY = Math.min(loc1.getBlockY(), loc2.getBlockY());

        var topZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());
        var botZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());

        var volume = new ArrayList<Location>();
        for (int x = botX; x <= topX; x++)
            for (int y = botY; y <= topY; y++)
                for (int z = botZ; z <= topZ; z++)
                    volume.add(new Location(world, x, y, z));

        return volume;
    }

    public String formatNumber(double v) {
        if (v < 0) return DECIMAL_FORMAT.format(v);
        var value = (long) v;
        if (v < 1_000) return String.valueOf(value);

        var entry = suffixes.floorEntry(value);
        var divideBy = entry.getKey();
        var suffix = entry.getValue();

        var truncated = value / (divideBy / 10);
        var hasDecimal = truncated < 100 && (truncated / 10d) != (truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public List<Block> getRelativeBlocks(Block block, int radius, int amount,
                                         boolean randomX, boolean randomY, boolean randomZ) {
        var blocks = new ArrayList<Block>();
        var r = radius / 2;

        var random = new Random();
        for (int i = 0; i < amount; i++) {
            var x = randomX ? random.nextInt(radius) - r : 0;
            var y = randomY ? random.nextInt(radius) - r : 0;
            var z = randomZ ? random.nextInt(radius) - r : 0;
            blocks.add(block.getRelative(x, y, z));
        }

        return blocks;
    }

    public ItemStack getTexturedItemStack(String key, Map<String, NBTBase> nbt) {
        var itemStack = new ItemStack(Material.CLAY_BALL);
        var nmsItem = CraftItemStack.asNMSCopy(itemStack);

        var tag = nmsItem.getOrCreateTag();
        tag.setString("beeswarm", key.toLowerCase());
        for (var e : nbt.entrySet())
            tag.set(e.getKey(), e.getValue());
        nmsItem.setTag(tag);

        return CraftItemStack.asBukkitCopy(nmsItem);
    }

    public ItemStack getTexturedItemStack(String key) {
        return getTexturedItemStack(key, Map.of());
    }

    @SuppressWarnings("deprecation")
    public ItemStack getProfileSkull(String name) {
        var url = getPngStorageUrl("entity/" + name);

        var texture = new ItemStack(Material.SKULL_ITEM, 1, (short) 1, (byte) SkullType.PLAYER.ordinal());
        var skullMeta = (SkullMeta) texture.getItemMeta();
        skullMeta.setPlayerProfile(PlayerProfileUtil.makeProfileWithSkin(url));
        texture.setItemMeta(skullMeta);

        return texture;
    }

    public String getPngStorageUrl(String path) {
        return "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/textures/" + path + ".png";
    }

}
