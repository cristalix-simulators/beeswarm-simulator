package dev.matswuuu.beeswarm.queue.initializer;

import com.destroystokyo.paper.PaperConfig;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.spigotmc.AsyncCatcher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ConstantsInitializer {

    @PostConstruct
    public void init() {
//        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;
//        EntityHuman.DISABLE_ATTACK_CRIT = true;
//        EntityHuman.DISABLE_ATTACK_SWEEP = true;
//        PaperConfig.savePlayerData = false;
//
//        AsyncCatcher.enabled = true;
//        AdvancementDataWorld.REGISTRY.a();
//        Bukkit.getServer().clearRecipes();
    }

}
