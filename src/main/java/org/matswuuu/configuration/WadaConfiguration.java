package org.matswuuu.configuration;

import dev.matswuuu.plugin.AbstractSpringPlugin;
import org.bukkit.Bukkit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.wada.Wada;

import java.util.logging.Level;

@Configuration
public class WadaConfiguration {

    @Bean
    public Wada wada(AbstractSpringPlugin plugin) {
        var wada = Wada.initialize(plugin);
        wada.getModLoader().loadModsFromFolder(true);
        return wada;
    }

}
