package dev.matswuuu.beeswarm;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import dev.matswuuu.sprukkit.library.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.annotation.SprukkitApplication;
import dev.matswuuu.sprukkit.library.configuration.database.mongo.MongoConfiguration;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.AdvancementDataWorld;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import net.minecraft.server.v1_12_R1.World;
import org.apache.commons.lang.text.StrSubstitutor;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.builder.api.*;
import org.apache.logging.log4j.core.config.builder.impl.BuiltConfiguration;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.slf4j.SLF4JLoggerContext;
import org.bukkit.Bukkit;
import org.slf4j.MDC;
import org.spigotmc.SpigotConfig;
import org.spigotmc.SpigotWorldConfig;
import org.springframework.boot.logging.logback.LogbackLoggingSystem;
import ru.cristalix.core.BukkitCorePlugin;
import ru.cristalix.core.realm.IRealmService;

import java.util.logging.LogManager;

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
