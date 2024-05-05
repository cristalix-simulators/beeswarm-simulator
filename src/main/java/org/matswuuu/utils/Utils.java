package org.matswuuu.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.user.User;
import ru.cristalix.core.item.ItemModifier;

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
        val hasDecimal = truncated < 100 && (truncated / 10d) != ((double) truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public List<Block> getRelativeBlocks(Block block, int radius, int amount) {
        val blocks = new ArrayList<Block>();

        val random = new Random();
        for (int i = 0; i < amount; i++) {
            val x = radius - random.nextInt(radius);
            val y = radius - random.nextInt(radius);
            val z = radius - random.nextInt(radius);

            blocks.add(block.getRelative(x, y, z));
        }

        return blocks;
    }

    public ItemStack getTexturedItemStack(String key) {
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", key);

        return ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();
    }

    public void sendMessage(User user, String message) {
        Anime.killboardMessage(user.getPlayer(), message);
    }

    public void logCheater(Player player, String message) {
        System.out.println("§cCHEAT: " + player.getName() + ": " + message);
    }

}
