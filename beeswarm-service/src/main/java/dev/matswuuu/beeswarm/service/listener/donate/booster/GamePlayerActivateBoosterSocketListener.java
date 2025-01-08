package dev.matswuuu.beeswarm.service.listener.donate.booster;

import dev.matswuuu.beeswarm.service.event.GamePlayerBuyDonateEvent;
import dev.matswuuu.beeswarm.service.service.donate.booster.BoosterDispatcher;
import dev.matswuuu.beeswarm.service.service.donate.booster.BoosterHandler;
import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.GamePlayerActivateBoosterPacket;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerActivateBoosterSocketListener {

    BoosterDispatcher boosterDispatcher;
    BoosterHandler boosterHandler;

    @SocketHandler(
            value = GamePlayerActivateBoosterPacket.class,
            notification = true
    )
    public void onPlayerBuyBooster(RealmId realmId, GamePlayerActivateBoosterPacket packet) {
        var playerId = packet.getPlayerId();
        var boosterName = packet.getBoosterName();
        log.info("Player {} activated booster {} from {}", playerId, boosterName, realmId);

        var booster = boosterDispatcher.fromBoosterName(boosterName, playerId);
        boosterHandler.addBooster(booster);
    }

}
