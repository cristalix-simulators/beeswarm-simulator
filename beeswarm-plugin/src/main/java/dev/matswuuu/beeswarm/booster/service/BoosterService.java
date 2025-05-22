package dev.matswuuu.beeswarm.booster.service;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.event.BoosterStopEvent;
import dev.matswuuu.beeswarm.booster.event.PlayerBuyBoosterEvent;
import dev.matswuuu.beeswarm.booster.event.PlayerRewardForBoosterThxEvent;
import dev.matswuuu.beeswarm.booster.event.PlayerThxBoosterEvent;
import dev.matswuuu.beeswarm.booster.handler.BoosterHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.Topics;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.SoundUtil;
import dev.matswuuu.sprukkit.util.NumberFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tab.ITabService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;
import ru.cristalix.wada.util.ModTransfer;
import ru.cristalix.wada.util.WadaUtil;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterService {

    @Getter
    Map<String, Booster> runningBoosters = new HashMap<>();
    Map<String, UUID> wadaBoosters = new HashMap<>();
    BeeService beeService;
    ITabService tabService;
    ReplyingKafkaTemplate<String, Object, Object> kafkaTemplate;
    Set<BoosterHandler> boosterHandlers;
    Wada wada;

    private long feedBeesForThx(User gamePlayer, double multiplier) {
        var bees = gamePlayer.getBees().getNotNullBees();
        var totalBond = bees.stream().mapToLong(Bee::getBond).sum();
        var bond = (long) (totalBond * multiplier) / bees.size();
        for (var bee : bees) {
            beeService.feedBee(gamePlayer, bee, bond);
        }
        return bond;
    }

    private void thxBuyer(User buyer, UUID thankedPlayer) {
        tabService.getTabView(thankedPlayer).getFormattedComponent(thankedPlayer).thenAccept(component -> {
            var multiplier = 0.002;
            var bond = feedBeesForThx(buyer, multiplier);
            MessageUtil.sendMessage(
                    buyer,
                    Color.LIGHT_GREEN,
                    I18N.BEESWARM_CHAT_BOOSTER_THX_YOU,
                    component.toLegacyText(), multiplier * 100, "", NumberFormatter.formatNumber(bond)
            );
        });
    }

    private void thx(User thankedPlayer, UUID buyer) {
        tabService.getTabView(buyer).getFormattedComponent(buyer).thenAccept(component -> {
            var multiplier = 0.02;
            var bond = feedBeesForThx(thankedPlayer, multiplier);
            MessageUtil.sendMessage(
                    thankedPlayer,
                    Color.LIGHT_GREEN,
                    I18N.BEESWARM_CHAT_BOOSTER_THX_IT,
                    component.toLegacyText(), (int) (multiplier * 100), "", NumberFormatter.formatNumber(bond)
            );
        });
    }

    public void startBooster(Booster booster) {
        var event = new PlayerBuyBoosterEvent(booster);
        kafkaTemplate.sendAndReceive(new ProducerRecord<>(Topics.BOOSTER, event));
    }

    public CompletableFuture<String> stopBooster(String queueId) {
        var event = new BoosterStopEvent(queueId);
        return kafkaTemplate.sendAndReceive(new ProducerRecord<>(Topics.BOOSTER, event))
                .thenApply(response -> String.format(I18NPattern.BOOSTER_REPLY_PATTERN, response.value()));
    }

    public void playerThx(User gamePlayer) {
        var event = new PlayerThxBoosterEvent(gamePlayer.getId());
        kafkaTemplate.sendAndReceive(new ProducerRecord<>(Topics.BOOSTER, event)).thenAccept(response -> {
            var e = (PlayerRewardForBoosterThxEvent) response.value();
            var boosters = e.getBoosters();

            for (var booster : boosters) {
                thx(gamePlayer, booster.getBuyer());
                var buyer = GamePlayerUtil.getGamePlayer(booster.getBuyer());
                if (buyer != null) thxBuyer(buyer, gamePlayer.getId());
            }
        });
    }

    public void applyBooster(Booster booster, Collection<Player> players) {
        var queueId = booster.getQueueId();
        runningBoosters.put(queueId, booster);

        var ids = WadaUtil.playersToUUIDCollection(players);

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;
            var relevantPlayers = handler.getPlayers(booster);
            if (!relevantPlayers.containsAll(ids)) continue;

            handler.buildBooster(booster).thenAccept(wadaBooster -> {
                handler.applyBooster(players, booster);
                SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                wadaBooster.send(players);
                wadaBoosters.put(queueId, wadaBooster.getUuid());
            });
        }
    }

    public void applyBooster(Booster booster) {
        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;
            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            applyBooster(booster, players);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        }
    }

    public void removeBooster(Booster booster) {
        var queueId = booster.getQueueId();
        runningBoosters.remove(queueId);
        var wadaBoosterId = wadaBoosters.remove(queueId);
        if (wadaBoosterId == null) return;

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;

            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            wada.getBoosterDispatcher().remove(wadaBoosterId, players);
            handler.removeBooster(players, booster);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        }
    }

    public void extendBooster(Booster booster) {
        var queueId = booster.getQueueId();
        var oldBooster = runningBoosters.put(queueId, booster);
        if (oldBooster == null) return;

        var milliseconds = booster.getEndTime() - oldBooster.getEndTime();

        for (var handler : boosterHandlers) {
            if (!handler.match(booster)) continue;

            var players = WadaUtil.UUIDToPlayersCollection(handler.getPlayers(booster));
            handler.extendBooster(players, booster, milliseconds);
            SoundUtil.playSound(players, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

            new ModTransfer()
                    .writeByte(1)
                    .writeUUID(wadaBoosters.get(queueId))
                    .writeLong(booster.getEndTime())
                    .send("w2:booster_extend", players);
        }
    }

}
