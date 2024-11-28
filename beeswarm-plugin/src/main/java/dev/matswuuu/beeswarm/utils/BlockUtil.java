package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.MCUtil;
import net.minecraft.server.v1_12_R1.PacketPlayOutBlockChange;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@UtilityClass
public class BlockUtil {

    @SuppressWarnings("deprecation")
    public Collection<Block> copyBlocks(Location mid1, Location mid2,
                                        World world, Collection<Block> blocks) {
        var differenceX = mid1.getX() - mid2.getX();
        var differenceY = mid1.getY() - mid2.getY();
        var differenceZ = mid1.getZ() - mid2.getZ();
        blocks = new HashSet<>(blocks);

        blocks.removeIf(b -> b.getType() == Material.AIR);
        var copiedBlocks = blocks.stream()
                .collect(Collectors.toMap(
                        origin -> origin,
                        target -> new Location(
                                world,
                                target.getX() + differenceX,
                                target.getY() + differenceY,
                                target.getZ() + differenceZ
                        ).getBlock())
                );

        for (var e : copiedBlocks.entrySet()) {
            var origin = e.getKey();
            var target = e.getValue();
            target.setType(origin.getType());
            target.setData(origin.getData());
        }

        return copiedBlocks.values();
    }

    public List<Vector> blocksToVectors(Collection<Block> blocks) {
        return blocks.stream()
                .map(b -> new Vector(b.getX(), b.getY(), b.getZ()))
                .toList();
    }

    public void sendFakeBlock(Player player, Block block,
                              Material material, int data) {
        sendFakeBlock(player, block.getLocation(), material, data);
    }

    public void sendFakeBlock(Player player, Location location,
                              Material material, int data) {
        var packet = new PacketPlayOutBlockChange(MCUtil.getNMSWorld(player), MCUtil.toBlockPosition(location));
        packet.block = net.minecraft.server.v1_12_R1.Block.getByCombinedId(material.getId() + (data << 12));
        PlayerUtil.sendPacket(player, packet);
    }

}
