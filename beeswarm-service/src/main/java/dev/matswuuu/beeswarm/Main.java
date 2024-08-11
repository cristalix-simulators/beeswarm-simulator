package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.booster.BoosterListener;
import dev.matswuuu.beeswarm.packets.booster.PlayerStartBoosterPacket;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

public class Main {

    public static void main(String[] args) {
        var socketClient = ISocketClient.get();

        var capability = Capability.builder()
                .className(PlayerStartBoosterPacket.class.getName())
                .namespace("bss")
                .build();
        socketClient.registerCapability(capability);

        new BoosterListener().registerListeners();

    }

}