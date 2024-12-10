package dev.matswuuu.beeswarm.listener.donate.booster;

import dev.matswuuu.beeswarm.service.donate.booster.BoosterServiceHandler;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterStartPacket;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterStartSocketListener {

    BoosterServiceHandler boosterServiceHandler;

    @SocketHandler(
            value = BoosterStartPacket.class,
            notification = true
    )
    public void onPacketReceived(BoosterStartPacket packet) {
        var key = packet.getKey();
        var boosterData = packet.getBoosterData();
        boosterServiceHandler.startBooster(key, boosterData);
    }

}
