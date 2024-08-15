package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.beeswarm.util.RealmUtil;
import dev.matswuuu.sprukkit.service.packet.SocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.realm.RealmId;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class BoosterListener {

//    Map<String, List<Booster>>> queue = new HashMap<>();
    Map<String, Booster> active = new HashMap<>();

    @SocketHandler(
            value = PlayerBuyBoosterPacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerBuyBooster(RealmId realmId, PlayerBuyBoosterPacket packet) {
        var playerId = packet.getPlayerId();
        var boosterName = packet.getBoosterName();
        log.info("Player {} bought booster {} from {}",
                playerId, boosterName, RealmUtil.getRealmName(realmId));

//        queue.compute(boosterName, (_, v) -> v == null ? new HashMap<>() : v)
//                .compute(playerId, (_, v) -> v == null ? new ArrayList<>() : v)
//                .add(new Booster(playerId, boosterName, packet.getDuration()));
    }

    @SocketHandler(
            value = PlayerBuyBoosterPacket.class,
            namespace = BeeSwarm.NAMESPACE
    )
    public void onPlayerThxForBooster(RealmId realmId, PlayerThxForBoosterPacket packet) {
        var playerId = packet.getPlayerId();
        log.debug("Player {} thx for booster from {}",
                playerId, RealmUtil.getRealmName(realmId));

        var accountService = IAccountService.get();
        var honey = packet.getHoney();
        var players = packet.getPlayers();
        for (var booster : active.values()) {
            var thxPlayers = booster.getThxPlayers();
            if (thxPlayers.contains(playerId)) continue;
            thxPlayers.add(playerId);

//            accountService.getOriginalNameByUuid(booster.getPlayerId())
//                    .thenAccept(name -> honey.put(name, userHoney * 0.01));

        }
    }

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        for (var boosterName : active.values()) {
//            if (!booster.isEnded()) continue;


        }
    }

}
