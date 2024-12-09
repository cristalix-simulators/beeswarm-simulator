package dev.matswuuu.beeswarm.service.listener.donate;

import dev.matswuuu.beeswarm.service.event.GamePlayerBuyDonateEvent;
import dev.matswuuu.beeswarm.socket.packet.donate.GamePlayerBuyDonatePacket;
import dev.matswuuu.beeswarm.util.RealmUtil;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;

import java.util.ArrayList;
import java.util.HashMap;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerBuyDonateSocketListener {

    ApplicationEventPublisher publisher;

    @SocketHandler(
            value = GamePlayerBuyDonatePacket.class,
            notification = true
    )
    public void onPlayerBuyBooster(RealmId realmId, GamePlayerBuyDonatePacket packet) {
        log.info("Player {} bought {}, {} from {}",
                packet.getPlayerId(),
                packet.getDonateKey(),
                packet.getAmount(),
                RealmUtil.getRealmName(realmId)
        );
        publisher.publishEvent(GamePlayerBuyDonateEvent.fromPacket(packet));
    }

}
