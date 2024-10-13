package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.event.RealmStartEvent;
import dev.matswuuu.beeswarm.util.RealmUtil;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoosterListener {

    Map<String, List<Booster>> globalQueue = new HashMap<>();
    Map<String, Map<UUID, List<Booster>>> localQueue = new HashMap<>();
    ISocketClient socketClient;
    String socketNamespace;

    @EventListener(RealmStartEvent.class)
    public void onRealmStart(RealmStartEvent event) {
        var realmId = event.getRealmId();

        for (var boosters : globalQueue.values()) {
            if (!boosters.isEmpty() && boosters.getFirst().isStarted())
                socketClient.forward(realmId, getBoosterStartPacket(boosters.getFirst()));
        }

        for (var map : localQueue.values()) {
            for (var boosters : map.values()) {
                if (!boosters.isEmpty() && boosters.getFirst().isStarted())
                    socketClient.forward(realmId, getBoosterStartPacket(boosters.getFirst()));
            }
        }
    }

    @SocketHandler(
            value = PlayerBuyBoosterPacket.class,
            notification = true
    )
    public void onPlayerBuyBooster(RealmId realmId, PlayerBuyBoosterPacket packet) {
        var playerId = packet.getPlayerId();
        var playerName = packet.getPlayerName();
        var boosterName = packet.getBoosterName();
        var global = packet.isGlobal();
        var duration = packet.getDuration();
        var amount = packet.getAmount();

        log.info("Player {} bought booster {}:{} from {}",
                playerId, boosterName, amount, RealmUtil.getRealmName(realmId));

        for (int i = 0; i < amount; i++) {
            var booster = Booster.builder()
                    .initiator(playerId)
                    .initiatorName(playerName)
                    .name(boosterName)
                    .global(global)
                    .duration(duration)
                    .build();

            if (global) {
                globalQueue.compute(boosterName,
                        (_, v) -> v == null ? new ArrayList<>() : v).add(booster);
            } else {
                localQueue.putIfAbsent(boosterName, new HashMap<>());
                localQueue.get(boosterName).compute(playerId,
                        (_, v) -> v == null ? new ArrayList<>() : v).add(booster);
            }
        }
    }

    private BoosterStartPacket getBoosterStartPacket(Booster booster) {
        return BoosterStartPacket.builder()
                .playerId(booster.getInitiator())
                .playerName(booster.getInitiatorName())
                .boosterName(booster.getName())
                .global(booster.isGlobal())
                .build();
    }

    private BoosterEndPacket getBoosterEndPacket(Booster booster) {
        return BoosterEndPacket.builder()
                .playerId(booster.getInitiator())
                .playerName(booster.getInitiatorName())
                .boosterName(booster.getName())
                .global(booster.isGlobal())
                .build();
    }

    private void startBooster(Booster booster) {
        booster.start();
        socketClient.write(socketNamespace, getBoosterStartPacket(booster));
    }

    private void endBooster(Booster booster) {
        socketClient.write(socketNamespace, getBoosterEndPacket(booster));
    }

    @SocketHandler(
            value = PlayerThxForBooster.class,
            notification = true
    )
    public void onPlayerThxForBooster(RealmId realmId, PlayerThxForBooster packet) {
        var playerId = packet.getPlayerId();
        log.debug("Player {} thx for booster from {}",
                playerId, RealmUtil.getRealmName(realmId));

        for (var booster : packet.getBoosters()) {
            if (!globalQueue.containsKey(booster)) continue;

            var boosters = globalQueue.get(booster);
            if (!boosters.isEmpty())
                boosters.getFirst().getThxPlayers().add(playerId);
        }
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        for (var boosters : globalQueue.values()) {
            if (!boosters.isEmpty()) {
                var first = boosters.getFirst();
                if (!first.isStarted()) startBooster(first);
                else if (first.isEnded()) endBooster(boosters.removeFirst());
            }
        }

        for (var e : Map.copyOf(localQueue).entrySet()) {
            for (var e2 : e.getValue().entrySet()) {
                var boosters = e2.getValue();
                var first = boosters.getFirst();

                if (!first.isStarted()) {
                    startBooster(first);
                } else if (first.isEnded()) {
                    endBooster(first);
                    if (boosters.isEmpty()) localQueue.get(e.getKey()).remove(e2.getKey());
                }
            }
        }
    }

}
