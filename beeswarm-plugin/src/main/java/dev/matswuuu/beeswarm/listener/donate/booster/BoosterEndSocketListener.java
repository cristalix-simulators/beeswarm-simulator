package dev.matswuuu.beeswarm.listener.donate.booster;

import dev.matswuuu.beeswarm.service.donate.booster.BoosterServiceHandler;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterEndPacket;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterStartPacket;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterEndSocketListener {

    BoosterServiceHandler boosterServiceHandler;

    @SocketHandler(
            value = BoosterEndPacket.class,
            notification = true
    )
    public void onPacketReceived(BoosterEndPacket packet) {
        var boosterName = packet.getBoosterName();
        boosterServiceHandler.endBooster(boosterName);
    }

}
