package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.BeeSwarm;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerChatListener implements Listener {

    private static final String pattern = "%s [%d]: %s";

    ISocketClient socketClient = ISocketClient.get();
    IAccountService accountService = IAccountService.get();

    @EventHandler
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);
        var packet = new PlayerSendChatMessagePacket(
                event.getPlayer().getUniqueId(), event.getMessage());
        socketClient.write(BeeSwarm.NAMESPACE, packet);
    }

    public void onMessageReceived(RealmId realmId,
                                  PlayerSendChatMessagePacket packet) {
        accountService.getNameByUuid(packet.getPlayerId()).thenAccept(playerName ->
                Bukkit.broadcastMessage(pattern.formatted(playerName, realmId.getId(), packet.getMessage()))
        );
    }

}
