package org.matswuuu.configuration;

import org.matswuuu.BeeSwarmPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.wada.Wada;

@Configuration
public class WadaConfiguration {

    @Bean
    public Wada wada(BeeSwarmPlugin plugin) {
        var wada = Wada.initialize(plugin);
        wada.getModLoader().loadModsFromFolder(true);

        return wada;
    }

}
