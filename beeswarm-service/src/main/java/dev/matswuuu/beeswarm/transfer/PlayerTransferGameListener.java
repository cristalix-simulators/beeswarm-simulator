package dev.matswuuu.beeswarm.transfer;

import dev.matswuuu.beeswarm.booster.PlayerBuyBoosterPacket;
import dev.matswuuu.beeswarm.queue.PlayerTransferGamePacket;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.realm.RealmInfo;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Comparator;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerTransferGameListener {

    IRealmService realmService;
    ITransferService transferService;

    @SocketHandler(
            value = PlayerTransferGamePacket.class,
            notification = true
    )
    public void onPlayerTransfer(PlayerTransferGamePacket packet, RealmId from) {
        var playerId = packet.getPlayerId();
        var type = from.getTypeName().equals("TEST") ? "TEST" : "BSS";

        try {
            for (var r : realmService.getRealmsOfType(type)) {
                System.out.println(r.getGroupName() + " " + r.getRealmId());
                if ("BSS".equals(r.getGroupName())) System.out.println(type);
            }


        var realmInfo = realmService.getRealmsOfType(type).stream()
                .filter(r -> "BSS".equals(r.getGroupName()))
                .min(Comparator.comparing(RealmInfo::getCurrentPlayers))
                .orElseThrow(() -> new RuntimeException("Could not find free realm"));
        System.out.println(realmInfo);
        var realmId = realmInfo.getRealmId();

        log.info("Transfer player {} from {} to {}", playerId, from, realmId);
        transferService.transfer(playerId, realmId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
