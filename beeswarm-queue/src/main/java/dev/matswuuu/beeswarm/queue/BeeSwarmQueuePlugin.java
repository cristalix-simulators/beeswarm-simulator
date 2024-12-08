package dev.matswuuu.beeswarm.queue;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.library.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.annotation.SprukkitApplication;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.AdvancementDataWorld;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.World;
import org.spigotmc.AsyncCatcher;

@SprukkitApplication(BeeSwarmQueueApplication.class)
public class BeeSwarmQueuePlugin extends AbstractSpringPlugin {

    @Override
    public void onLoad() {
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        DefaultChunkData.biome = new EmptyChunkBiome();

        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;

        EntityHuman.DISABLE_ATTACK_CRIT = true;
        EntityHuman.DISABLE_ATTACK_SWEEP = true;

        World.DISABLE_BLOCK_PHYSICS = true;

        PaperConfig.savePlayerData = false;
    }

    @Override
    public void onEnable() {
        AsyncCatcher.enabled = true;
        AdvancementDataWorld.REGISTRY.a();
        super.onEnable();
    }

}
