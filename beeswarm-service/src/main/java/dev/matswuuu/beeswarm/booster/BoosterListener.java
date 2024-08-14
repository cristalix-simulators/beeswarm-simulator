package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.beeswarm.Main;
import dev.matswuuu.sprukkit.service.packet.SocketHandler;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;

@Component
public class BoosterListener {

    @SocketHandler(
            value = PlayerStartBoosterPacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerStartBooster(RealmId realmId, PlayerStartBoosterPacket packet) {
        System.out.println(123);
        System.out.println(packet.getBoosterName());
        System.out.println(realmId.getRealmName() + " " + realmId.getId());
    }

}
