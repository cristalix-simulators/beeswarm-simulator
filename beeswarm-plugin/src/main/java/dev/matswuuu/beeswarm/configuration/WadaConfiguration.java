package dev.matswuuu.beeswarm.configuration;

import dev.matswuuu.sprukkit.bootstarter.plugin.AbstractSpringPlugin;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextStartedEvent;
import org.springframework.context.event.ContextStoppedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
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
