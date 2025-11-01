package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.BiomeBase;
import net.minecraft.server.v1_12_R1.Chunk;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.block.CraftBlock;

@UtilityClass
public class BiomeUtil {

    @SuppressWarnings("deprecation")
    public void changeBiome(World world, Biome biome,
                            int x1, int x2, int z1, int z2) {
        var nmsWorld = WorldUtil.getNMSWorld(world);
        var bb = CraftBlock.biomeToBiomeBase(biome);
        var biomeId = BiomeBase.REGISTRY_ID.a(bb);

        for (var x = x1; x < x2; x++) {
            for (var z = z1; z < z2; z++) {
                int chunkX = x >> 4;
                int chunkZ = z >> 4;

                Chunk chunk = nmsWorld.getChunkAt(chunkX, chunkZ);
                byte[] biomeArray = chunk.getBiomeIndex();
                int localX = x & 0xF;
                int localZ = z & 0xF;

                biomeArray[localZ << 4 | localX] = (byte) biomeId;
            }
        }

        int minChunkX = x1 >> 4;
        int maxChunkX = x2 >> 4;
        int minChunkZ = z1 >> 4;
        int maxChunkZ = z2 >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                world.refreshChunk(cx, cz);
            }
        }
    }

}
