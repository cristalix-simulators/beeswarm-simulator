package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.booster.PlayerStartBoosterPacket;
import jakarta.annotation.PostConstruct;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

@Component
public class ServiceTest implements Listener {

    @PostConstruct
    public void init() {
//        var socketClient = ISocketClient.get();
//        var capability = Capability.builder()
//                .className(PlayerStartBoosterPacket.class.getName())
//                .namespace("bss")
//                .notification(true)
//                .build();
//        socketClient.registerCapability(capability);
    }

    @EventHandler
    public void player(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var boosterName = "test";

        var socketClient = ISocketClient.get();
        socketClient.write("bss", new PlayerStartBoosterPacket(player.getUniqueId(), boosterName));
        System.out.println(123);
    }

}
