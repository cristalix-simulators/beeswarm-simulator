package dev.matswuuu.beeswarm.configuration;

import dev.matswuuu.sprukkit.library.AbstractSpringPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.wada.Wada;

@Configuration
public class WadaConfiguration {

    @Bean
    public Wada wada(AbstractSpringPlugin plugin) {
        return Wada.initialize(plugin);
    }

}
