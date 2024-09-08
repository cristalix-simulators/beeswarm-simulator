package dev.matswuuu.beeswarm.invoice.booster;

import dev.matswuuu.beeswarm.BeeSwarm;
import dev.matswuuu.beeswarm.booster.BoosterEndPacket;
import dev.matswuuu.beeswarm.booster.BoosterStartPacket;
import dev.matswuuu.beeswarm.booster.PlayerBuyBoosterPacket;
import dev.matswuuu.beeswarm.booster.PlayerThxForBooster;
import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.commons.socket.SocketHandler;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoosterManager {

    GamePlayerService gamePlayerService;
    UserRepository userRepository;
    Map<String, BoosterData> boosters;

    ISocketClient socketClient = ISocketClient.get();
    Map<String, Booster> globalBoosters = new HashMap<>();
    Map<UUID, Booster> localBoosters = new HashMap<>();

    @GenericEventHandler
    public void onUserDonate(UserDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.BOOSTER) return;

        var player = event.getPlayer();
        var boosterData = boosters.get(element.name());
        var packet = PlayerBuyBoosterPacket.builder()
                .playerId(player.getUniqueId())
                .playerName(player.getName())
                .boosterName(boosterData.getName())
                .amount(event.getAmount())
                .global(boosterData.isGlobal())
                .duration(Duration.ofHours(boosterData.getHours()).toMillis())
                .build();
        socketClient.write(BeeSwarm.NAMESPACE, packet);
    }

    @SocketHandler(
            value = BoosterStartPacket.class,
            namespace = BeeSwarm.NAMESPACE,
            notification = true
    )
    public void onBoosterStart(BoosterStartPacket packet) {
        var boosterName = packet.getBoosterName();
        var boosterData = boosters.get(boosterName);
        var global = boosterData.isGlobal();

        var boosterBuilder = Wada.get().getBoosterDispatcher().boosterBuilder()
                .emoji(boosterData.getEmoji())
                .boost("+100%")
                .time(TimeUnit.HOURS.toSeconds(boosterData.getHours()))
                .canThx(global);

        var playerId = packet.getPlayerId();
        var initiator = packet.getPlayerName();
        if (global) {
            var booster = boosterBuilder.color(Color.LIGHT_BLUE)
                    .player(playerId)
                    .build();
            globalBoosters.put(boosterName,
                    new Booster(playerId, initiator, packet.getPlayerName(), booster));

            booster.thxPlayer(playerId);

            for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
                booster.send(user.getPlayer());
                userRepository.changeStats(user, boosterData.getBuff(), 1);
            }
        } else {
            var booster = boosterBuilder.color(Color.LIGHT_CIAN).build();
            localBoosters.put(playerId,
                    new Booster(playerId, initiator, packet.getPlayerName(), booster));

            var player = Bukkit.getPlayer(playerId);
            if (player != null) {
                booster.send(player);
                userRepository.changeStats(UserUtil.getUser(player), boosterData.getBuff(), 1);
            }
        }
    }

    @SocketHandler(
            value = BoosterEndPacket.class,
            namespace = BeeSwarm.NAMESPACE,
            notification = true
    )
    public void onBoosterEnd(BoosterEndPacket packet) {
        var boosterName = packet.getBoosterName();
        var boosterData = boosters.get(boosterName);

        if (packet.isGlobal()) {
            globalBoosters.remove(boosterName);
            for (var user : gamePlayerService.getOnlineGamePlayers(User.class))
                userRepository.changeStats(user, boosterData.getBuff(), -1);
        } else {
            var playerId = packet.getPlayerId();
            localBoosters.remove(playerId);
            userRepository.changeStats(UserUtil.getUser(playerId), boosterData.getBuff(), -1);
        }
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var player = user.getPlayer();

        for (var e : globalBoosters.entrySet()) {
            e.getValue().send(player);

            var boosterData = boosters.get(e.getKey());
            userRepository.changeStats(user, boosterData.getBuff(), 1);
        }

        var playerId = player.getUniqueId();
        if (localBoosters.containsKey(playerId)) {
            var booster = localBoosters.get(player.getUniqueId());
            booster.send(player);

            var boosterData = boosters.get(booster.name());
            userRepository.changeStats(user, boosterData.getBuff(), 1);
        }
    }

    public void thx(Player player) {
        var playerId = player.getUniqueId();

        var thxBoosters = globalBoosters.values().stream()
                .filter(booster -> booster.thxPlayer(playerId))
                .toList();
        var count = thxBoosters.size();

        if (count > 0) {
            var user = UserUtil.getUser(player);
            var honey = (long) user.getHoney() * (0.01 * count);
            user.setHoney(user.getHoney() + honey);

            var playerNames = thxBoosters.stream()
                    .map(Booster::initiatorName)
                    .collect(Collectors.joining(", "));
            I18n.sendTranslatableMessage(player, count == 1 ?
                    "beeswarm.boost.thx-player" :
                    "beeswarm.boost.thx-players", playerNames, Utils.formatNumber(honey  + 10));

            var names = thxBoosters.stream().map(Booster::name).toList();
            socketClient.write(BeeSwarm.NAMESPACE,
                    new PlayerThxForBooster(playerId, player.getName(), names));
        }
    }

    @SocketHandler(
            value = PlayerThxForBooster.class,
            namespace = BeeSwarm.NAMESPACE,
            notification = true
    )
    public void onPlayerThxForBooster(PlayerThxForBooster packet) {
        var playerId = packet.getPlayerId();

        for (var boosterName : packet.getBoosters()) {
            if (!globalBoosters.containsKey(boosterName)) continue;
            var booster = globalBoosters.get(boosterName);
            booster.thxPlayer(playerId);

            var initiator = UserUtil.getUser(booster.initiator());
            if (initiator != null) {
                var honey = initiator.getHoney() * 0.01;
                initiator.setHoney(initiator.getHoney() + honey);

                I18n.sendTranslatableMessage(initiator,
                        "beeswarm.boost.thx1", packet.getPlayerName(), Utils.formatNumber(honey + 10));
            }
        }
    }

}
