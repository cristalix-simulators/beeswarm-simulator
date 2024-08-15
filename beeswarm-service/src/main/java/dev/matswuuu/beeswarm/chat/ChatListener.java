package dev.matswuuu.beeswarm.chat;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.sprukkit.service.packet.SocketHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;

import java.io.IOException;

@Component
public class ChatListener {

    @SocketHandler(
            value = PlayerSendChatMessagePacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerSendChatMessage(PlayerSendChatMessagePacket packet) {
        ISocketClient.get().write(packet);
    }

}
