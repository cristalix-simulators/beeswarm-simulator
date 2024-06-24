package org.matswuuu.configuration;

import dev.matswuuu.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Server;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.IService;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.spy.BukkitSpyService;
import ru.cristalix.core.spy.ISpyService;
import ru.cristalix.core.tide.BukkitTideService;
import ru.cristalix.core.tide.ITideService;

@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CoreConfiguration {

    AbstractSpringPlugin plugin;
    Server server;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public CoreConfiguration(AbstractSpringPlugin plugin) {
        this.plugin = plugin;
        this.server = plugin.getServer();
    }

    @Bean
    public IInvoiceService invoiceService() {
        return new InvoiceService(ISocketClient.get());
    }

    @Bean
    public ITideService tideService() {
        return new BukkitTideService(plugin, server);
    }

    @Bean
    public ISpyService spyService() {
        return new BukkitSpyService(server);
    }

}
