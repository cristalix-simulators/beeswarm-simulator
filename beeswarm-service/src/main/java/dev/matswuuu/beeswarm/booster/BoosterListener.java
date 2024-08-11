package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.packets.booster.PlayerStartBoosterPacket;
import ru.cristalix.core.network.ISocketClient;

public class BoosterListener {

    public void registerListeners() {
        var socketClient = ISocketClient.get();

        socketClient.addListener(PlayerStartBoosterPacket.class, (realmId, packageData) -> {
            System.out.println(123);
            System.out.println(packageData.getBoosterName());
            System.out.println(realmId.getRealmName() + " " + realmId.getId());
        });
    }

}
