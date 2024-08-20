package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.beeswarm.util.RealmUtil;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;

import java.io.IOException;

@Component
@Slf4j
public class ChatListener {

    @SocketHandler(
            value = PlayerSendChatMessagePacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerSendChatMessage(PlayerSendChatMessagePacket packet) {
        log.debug("Received player {} message {} from {}",
                packet.getPlayerId(), packet.getMessage(), packet.getRealmId());
        ISocketClient.get().write(BeeSwarm.NAMESPACE, packet);
    }

}
