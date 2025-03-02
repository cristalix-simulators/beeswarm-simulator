package dev.matswuuu.beeswarm;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.library.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.annotation.SprukkitApplication;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.AdvancementDataWorld;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Bukkit;
import org.spigotmc.SpigotConfig;
import ru.cristalix.core.realm.IRealmService;

@SprukkitApplication(BeeSwarmApplication.class)
public class BeeSwarmPlugin extends AbstractSpringPlugin {

    @Override
    public void onEnable() {
        System.setProperty("realm.name", IRealmService.get().getCurrentRealmInfo().getRealmId().getRealmName());

        PacketPlayOutCustomPayload.MAX_SIZE *= 2;

        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;
        EntityHuman.DISABLE_ATTACK_CRIT = true;
        EntityHuman.DISABLE_ATTACK_SWEEP = true;
        AdvancementDataWorld.REGISTRY.a();
        PaperConfig.savePlayerData = false;
        SpigotConfig.logCommands = false;
        Bukkit.getServer().clearRecipes();
        World.DISABLE_BLOCK_PHYSICS = true;
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        DefaultChunkData.biome = new EmptyChunkBiome();
        super.onEnable();
    }

}
