package dev.matswuuu.beeswarm.queue.initializer;

import dev.matswuuu.beeswarm.queue.util.EmptyChunkGenerator;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class    WorldInitializer {

    private void createWorld() {

    }

    @PostConstruct
    public void init() {
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        DefaultChunkData.biome = new EmptyChunkBiome();
        World.DISABLE_BLOCK_PHYSICS = true;

        var emptyChunkGenerator = new EmptyChunkGenerator();

        var minecraftServer = MinecraftServer.SERVER;
        var server = minecraftServer.server;

        var world = Bukkit.getWorld("world");
        server.unloadWorld("world", false);

        var end = server.createWorld("end", org.bukkit.World.Environment.THE_END, emptyChunkGenerator);
        end.setGameRuleValue("doDaylightCycle", "false");
        end.setGameRuleValue("doWeatherCycle", "false");
        end.setSpawnLocation(0, 90, 0);

        var worldServer = ((CraftWorld) end).getHandle();
        var worlds = server.worlds;
        worlds.clear();
        worlds.put(end.getName(), end);

        minecraftServer.worlds.clear();
        minecraftServer.worldServer = new WorldServer[1];
        minecraftServer.worldServer[0] = worldServer;

        worldServer.getPlayerChunkMap().a(1);

        minecraftServer.worlds.add(worldServer);

        try {
            FileUtils.deleteDirectory(world.getWorldFolder());
        } catch (Exception e) {
            log.error("error deleting world", e);
        }
    }

}
