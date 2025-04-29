package dev.matswuuu.beeswarm.service.chat.listener;

import dev.matswuuu.beeswarm.chat.PlayerSendChatMessagePacket;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CChatListener {

    ISocketClient socketClient;
    String socketNamespace;

    @SocketHandler(PlayerSendChatMessagePacket.class)
    public void onPlayerSendChatMessage(PlayerSendChatMessagePacket packet) {
        log.info("Received message from realm with id {}, player {}: '{}'",
                packet.getRealmId(), packet.getPlayerId(), packet.getMessage());
        socketClient.write(socketNamespace, packet);
    }

}
