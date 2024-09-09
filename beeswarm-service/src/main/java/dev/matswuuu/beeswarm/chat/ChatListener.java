package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.network.ISocketClient;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatListener {

    IAccountService accountService = IAccountService.get();

    @SocketHandler(
            value = PlayerSendChatMessagePacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerSendChatMessage(PlayerSendChatMessagePacket packet) {
        accountService.getNameByUuid(packet.getPlayerId()).thenAccept(name ->
                log.info("Received message from realm with id {}, player {}({}): '{}'",
                        packet.getRealmId(), name, packet.getPlayerId(), packet.getMessage())
        );

        ISocketClient.get().write(BeeSwarm.NAMESPACE, packet);
    }

}
