package dev.matswuuu.beeswarm.world;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.library.game.world.GameWorldConfiguration;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.AdvancementDataWorld;
import net.minecraft.server.v1_12_R1.Chunk;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Bukkit;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties("game.world.beeswarm")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeSwarmWorldConfiguration  {

    List<BeeSwarmWorld> worlds;

    @Bean
    public Map<String, BeeSwarmWorld> beeSwarmWorlds() {
        return worlds.stream().collect(Collectors.toMap(
                BeeSwarmWorld::getMapName,
                w -> w,
                (_, v) -> v,
                LinkedHashMap::new)
        );
    }

}
