package dev.matswuuu.beeswarm.queue.listener.player;

import dev.matswuuu.beeswarm.queue.PlayerTransferGamePacket;
import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinTransferListener {

    ISocketClient socketClient;
    String socketNamespace;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var id = event.getPlayer().getUniqueId();
        var packet = new PlayerTransferGamePacket(id);
        socketClient.write(socketNamespace, packet);
    }

}
