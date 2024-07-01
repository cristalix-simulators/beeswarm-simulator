package org.matswuuu.configuration;

import dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import ru.cristalix.wada.Wada;

@Configuration
public class WadaConfiguration {

    @Bean
    public Wada wada(AbstractSpringPlugin plugin) {
        var wada = Wada.initialize(plugin);
        wada.getModLoader().loadModsFromFolder(true);

        return wada;
    }

}
