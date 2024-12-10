package dev.matswuuu.beeswarm.listener.donate;

import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.network.SocketClient;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDonateBuyEventListener {

    String socketNamespace;
    ISocketClient socketClient;

    @GenericEventHandler
    public void onEvent(GamePlayerDonateEvent event) {
        var element = event.getElement();
        var socketPacket = GamePlayerBuyDonatePacket.builder()
                .playerId(event.getGamePlayer().getId())
                .donateKey(element.name())
                .amount(event.getAmount())
                .category(element.category())
                .build();
        socketClient.write(socketNamespace, socketPacket);
    }

}
