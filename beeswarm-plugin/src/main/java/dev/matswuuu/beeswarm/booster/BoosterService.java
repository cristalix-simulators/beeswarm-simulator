package dev.matswuuu.beeswarm.booster;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.booster.event.*;
import dev.matswuuu.beeswarm.booster.handler.BoosterHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.SoundUtil;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.util.NumberFormatter;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.booster.data.BoosterSettings;
import gg.cristalix.wada.transfer.ModTransfer;
import gg.cristalix.wada.util.WadaUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.tab.ITabService;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterService {

    public static final String NAMESPACE = System.getenv("SPRUKKIT_SOCKET_NAMESPACE");

    @Getter
    Map<String, Booster> runningBoosters = new HashMap<>();
    Map<String, gg.cristalix.wada.component.booster.data.Booster> wadaBoosters = new HashMap<>();
    BeeService beeService;
    ITabService tabService;
    ISocketClient socketClient;
    Set<BoosterHandler> boosterHandlers;

    private static void reply(User gamePlayer, Booster booster, String key) {
        var i18n = String.format(I18NPattern.BOOSTER_REPLY_PATTERN, key);
        var reply = switch (key) {
            case "scheduled": {
                yield I18n.of(i18n, booster.getLocalizedName());
            }
            default:
                yield null;
        };

        if (reply != null) {
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, reply);
        }
    }

    @PostConstruct
    public void init() {
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(BoosterStartPayload.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build(),
                Capability.builder()
                        .className(BoosterEndPayload.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build(),
                Capability.builder()
                        .className(BoosterExtendPayload.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build(),
                Capability.builder()
                        .className(PlayerRewardForBoosterThxPayload.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build()
        );

        socketClient.addListener(BoosterStartPayload.class, (_, payload) -> {
            startBooster(payload.getBooster());
        });

        socketClient.addListener(BoosterEndPayload.class, (_, payload) -> {
            removeBooster(payload.getBooster());
        });

        socketClient.addListener(BoosterExtendPayload.class, (_, payload) -> {
            extendBooster(payload.getBooster());
        });

        socketClient.addListener(PlayerRewardForBoosterThxPayload.class, (_, payload) -> {
            User gamePlayer = GamePlayerUtil.getGamePlayer(payload.getTarget());

            for (Booster booster : payload.getBoosters()) {
                updateBooster(booster);

                if (gamePlayer != null) {
                    thx(gamePlayer, booster.getBuyer());
                }

                User buyer = GamePlayerUtil.getGamePlayer(booster.getBuyer());
                if (buyer != null) {
                    thxBuyer(buyer, payload.getTarget());
                }
            }
        });


        var settings = BoosterSettings.builder()
                .maxVisible(5)
                .build();
        Wada.get().getBoosterManager().setSettings(settings);
    }

    private void broadcastBoosterEnable(Collection<? extends Player> players, gg.cristalix.wada.component.booster.data.Booster booster) {
        for (var player : players) {
            new ModTransfer()
                    .writeByte(3)
                    .modify(booster::serialize)
                    .writeBoolean(booster.isThanking(player))
                    .send("w4:b12r:enable", player);
        }
    }

    private void broadcastBoosterDisable(Collection<? extends Player> players, gg.cristalix.wada.component.booster.data.Booster booster) {
        new ModTransfer()
                .writeByte(1)
                .writeUUID(booster.getUuid())
                .send("w4:b12r:disable", players);
    }

    private long feedBeesForThx(User gamePlayer, double multiplier) {
        var bees = gamePlayer.getBees().getNotNullBees();
        var totalBond = bees.stream().mapToLong(Bee::getBond).sum();
        var bond = (long) (totalBond * multiplier) / bees.size() + 100;
        for (var bee : bees) {
            var xp = beeService.getFeedXp(gamePlayer, bond);
            beeService.feedBee(gamePlayer, bee, xp);
        }
        return Math.max(Long.MAX_VALUE / 2, bond);
    }

    public void thxBuyer(User buyer, UUID thankedPlayer) {
        tabService.getTabView(thankedPlayer).getFormattedComponent(thankedPlayer).thenAccept(component -> {
            var multiplier = 0.002;
            var bond = feedBeesForThx(buyer, multiplier);
            MessageUtil.sendMessage(
                    buyer,
                    Palette.GREEN_LIGHT,
                    I18N.BEESWARM_CHAT_BOOSTER_THX_YOU,
                    component.toLegacyText(), multiplier * 100, "", NumberFormatter.formatNumber(bond)
            );
        });
    }

    public void thx(User thankedPlayer, UUID buyer) {
        tabService.getTabView(buyer).getFormattedComponent(buyer).thenAccept(component -> {
            var multiplier = 0.02;
            var bond = feedBeesForThx(thankedPlayer, multiplier);
            MessageUtil.sendMessage(
                    thankedPlayer,
                    Palette.GREEN_LIGHT,
                    I18N.BEESWARM_CHAT_BOOSTER_THX_IT,
                    component.toLegacyText(), (int) (multiplier * 100), "", NumberFormatter.formatNumber(bond)
            );
        });
    }

    public void startBooster(User gamePlayer, Booster booster) {
        socketClient.writeAndAwaitResponse(NAMESPACE, new PlayerBuyBoosterPayload(booster)).thenAccept(response ->
                reply(gamePlayer, booster, ((PlayerBuyBoosterPayload) response).getResponse())
        ).exceptionally(e -> {
            e.printStackTrace();
            return null;
        });
    }

    public CompletableFuture<String> stopBooster(String queueId) {
        return socketClient.writeAndAwaitResponse(NAMESPACE, new BoosterStopPayload(queueId))
                .thenApply(response -> String.format(I18NPattern.BOOSTER_REPLY_PATTERN, ((BoosterStopPayload) response).getResponse()));
    }

    public void playerThx(User gamePlayer) {
        socketClient.write(NAMESPACE, new PlayerThxBoosterPayload(gamePlayer.getId()));
    }

    public void applyBooster(Booster booster, Collection<Player> players) {
        var queueId = booster.getQueueId();
        var ids = WadaUtil.playersToUUIDCollection(players);

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;
            var relevantPlayers = handler.getPlayers(booster);
            if (!relevantPlayers.containsAll(ids)) continue;

            handler.applyBooster(players, booster);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

            if (wadaBoosters.containsKey(queueId)) {
                var wadaBooster = wadaBoosters.get(queueId);
                broadcastBoosterEnable(players, wadaBooster);
            } else {
                handler.buildBooster(booster).thenAccept(wadaBooster -> {
                    wadaBoosters.put(queueId, wadaBooster);
                    broadcastBoosterEnable(players, wadaBooster);
                });
            }
        }
    }

    public Booster updateBooster(Booster booster) {
        var queueId = booster.getQueueId();
        new ModTransfer()
                .writeByte(1)
                .send("w4:b12r:thx:visual", WadaUtil.UUIDToPlayersCollection(booster.getThxPlayers()));
        return runningBoosters.put(queueId, booster);
    }

    public void startBooster(Booster booster) {
        runningBoosters.put(booster.getQueueId(), booster);
        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;

            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            applyBooster(booster, players);
        }
    }

    public void removeBooster(Booster booster) {
        var queueId = booster.getQueueId();
        runningBoosters.remove(queueId);
        var wadaBooster = wadaBoosters.remove(queueId);
        if (wadaBooster == null) return;

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;

            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            broadcastBoosterDisable(players, wadaBooster);
            handler.removeBooster(players, booster);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        }
    }

    public void extendBooster(Booster booster) {
        var queueId = booster.getQueueId();
        var oldBooster = updateBooster(booster);
        if (oldBooster == null) return;

        var wadaBooster = wadaBoosters.get(queueId);
        if (wadaBooster == null) return;

        var milliseconds = booster.getEndTime() - oldBooster.getEndTime();
        wadaBooster.setTimestamp(booster.getStartTime(), booster.getEndTime());

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;

            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            handler.extendBooster(players, booster, milliseconds);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

            new ModTransfer()
                    .writeByte(1)
                    .writeUUID(wadaBooster.getUuid())
                    .writeLong(booster.getEndTime())
                    .send("w4:b12r:time:end", players);
        }
    }

}
