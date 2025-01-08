package dev.matswuuu.beeswarm.item.special.donate;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.GamePlayerActivateBoosterPacket;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerUseDonateBoosterItemListener {

    String socketNamespace;
    ISocketClient socketClient;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<DonateBoosterItem> event) {
        var playerId = event.getGamePlayer().getId();
        var boosterName = event.getItem().getName();
        var packet = new GamePlayerActivateBoosterPacket(playerId, boosterName);
        socketClient.write(socketNamespace, packet);
    }

}
