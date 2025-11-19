package dev.matswuuu.beeswarm;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.BeeSwarmApplication;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.SprukkitApplication;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.AdvancementDataWorld;
import net.minecraft.server.v1_12_R1.DedicatedServer;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Bukkit;
import org.spigotmc.SpigotConfig;

@SprukkitApplication(BeeSwarmApplication.class)
public class BeeSwarmPlugin extends AbstractSpringPlugin {

    @Override
    public void onLoad() {
        super.onLoad();
        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;
        EntityHuman.DISABLE_ATTACK_CRIT = true;
        EntityHuman.DISABLE_ATTACK_SWEEP = true;
        AdvancementDataWorld.REGISTRY.a();
        PaperConfig.savePlayerData = false;
        SpigotConfig.logCommands = false;
        Bukkit.getServer().clearRecipes();
        World.DISABLE_BLOCK_PHYSICS = true;
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        PaperConfig.suggestPlayersWhenNullTabCompletions = false;
        var propertyManager = DedicatedServer.SERVER.getPropertyManager();
        propertyManager.setProperty("allow-flight", true);
    }

}
