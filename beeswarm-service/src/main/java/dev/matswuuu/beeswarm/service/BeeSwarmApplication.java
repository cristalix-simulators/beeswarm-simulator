package dev.matswuuu.beeswarm.service;

import dev.matswuuu.beeswarm.service.booster.BoosterService;
import dev.matswuuu.beeswarm.service.discord.NotificationService;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.microservice.MicroServicePlatform;
import ru.cristalix.core.microservice.MicroserviceBootstrap;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.realm.RealmKind;
import ru.cristalix.core.realm.RealmService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class BeeSwarmApplication {

    public static final String NAMESPACE = System.getenv("SPRUKKIT_SOCKET_NAMESPACE");
    public static final String PROFILE = System.getenv("SPRING_PROFILES_ACTIVE");
    public static final String DISCORD_TOKEN = System.getenv("DISCORD_TOKEN");

    static void main(String[] args) {
        MicroServicePlatform platform = new MicroServicePlatform(1);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
                0,
                Thread.ofVirtual().factory()
        );
        MicroserviceBootstrap.bootstrap(platform);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            scheduler.shutdownNow();
            CoreApi.get().stop();
        }));

        initRealm();

        NotificationService notificationService = new NotificationService();
        BoosterService boosterService = new BoosterService(notificationService, IAccountService.get(), ISocketClient.get(), scheduler);
        boosterService.init();
    }

    public static void initRealm() {
        CoreApi coreApi = CoreApi.get();
        RealmService service = new RealmService(
                coreApi.bus(),
                coreApi.getSocketClient()
        );

        coreApi.registerService(IRealmService.class, service);

        RealmInfo realmInfo = service.getCurrentRealmInfo();
        realmInfo.setRealmKind(RealmKind.SERVICE);
    }


}
