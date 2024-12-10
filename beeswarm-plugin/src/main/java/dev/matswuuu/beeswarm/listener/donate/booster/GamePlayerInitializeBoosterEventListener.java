package dev.matswuuu.beeswarm.listener.donate.booster;

import dev.matswuuu.beeswarm.service.donate.booster.BoosterServiceHandler;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterEndPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeBoosterEventListener {

    BoosterServiceHandler boosterServiceHandler;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        boosterServiceHandler.applyBoosters(event.getGamePlayer().getId());
    }

}
