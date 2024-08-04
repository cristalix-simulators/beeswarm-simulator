package dev.matswuuu.beeswarm.configuration;

import dev.matswuuu.sprukkit.bootstarter.plugin.AbstractSpringPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.wada.Wada;

@Configuration
public class WadaConfiguration {

    @Bean
    public Wada wada(AbstractSpringPlugin plugin) {
        var wada = Wada.initialize(plugin);
        wada.getCustomNameTag().enable(false);
        return wada;
    }

}
