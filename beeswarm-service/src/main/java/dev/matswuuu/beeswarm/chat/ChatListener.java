package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.network.ISocketClient;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ChatListener {

    IAccountService accountService = IAccountService.get();
    String socketNamespace;

    @SocketHandler(PlayerSendChatMessagePacket.class)
    public void onPlayerSendChatMessage(PlayerSendChatMessagePacket packet) {
        accountService.getNameByUuid(packet.getPlayerId()).thenAccept(name ->
                log.info("Received message from realm with id {}, player {}({}): '{}'",
                        packet.getRealmId(), name, packet.getPlayerId(), packet.getMessage())
        );

        ISocketClient.get().write(socketNamespace, packet);
    }

}
