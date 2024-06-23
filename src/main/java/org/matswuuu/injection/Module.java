package org.matswuuu.injection;

import com.google.inject.AbstractModule;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Server;
import org.matswuuu.BeeSwarmPlugin;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.IService;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.spy.BukkitSpyService;
import ru.cristalix.core.spy.ISpyService;
import ru.cristalix.core.tide.BukkitTideService;
import ru.cristalix.core.tide.ITideService;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Module extends AbstractModule {

    BeeSwarmPlugin beeSwarm;
    GuiceInjector injector;
    CoreApi coreApi = CoreApi.get();
    Server server;

    public Module(BeeSwarmPlugin beeSwarm, GuiceInjector injector) {
        this.beeSwarm = beeSwarm;
        this.injector = injector;
        this.server = beeSwarm.getServer();
    }

    @Override
    protected void configure() {
        bind(BeeSwarmPlugin.class).toInstance(beeSwarm);
        bind(GuiceInjector.class).toInstance(injector);
        bind(GsonManager.class).toInstance(new GsonManager());

        registerCoreService(IInvoiceService.class, new InvoiceService(ISocketClient.get()));
        registerCoreService(ITideService.class, new BukkitTideService(beeSwarm, server));
        registerCoreService(ISpyService.class, new BukkitSpyService(server));
    }

    private <T extends IService> void registerCoreService(Class<T> clazz, T service) {
        coreApi.registerService(clazz, service);
        bind(clazz).toInstance(service);
    }

}