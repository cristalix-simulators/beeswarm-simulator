package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.payload.effect.EffectsUpdatePayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EffectService {

    @Getter
    Map<String, EffectContainer> globalEffects = new HashMap<>();
    GamePlayerService gamePlayerService;
    MessageService messageService;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void updateGlobalEffects() {
        var effects = globalEffects.values().stream()
                .filter(EffectContainer::isEnded)
                .collect(Collectors.toSet());
        for (var effect : effects) {
            removeGlobalEffect(effect.getEffectId());
        }
    }

    @GenericEventHandler
    public void onModLoaded(BeeSwarmModLoadedEvent event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        userEffects.entrySet().removeIf(e -> e.getValue().isEnded());
        for (var effect : userEffects.values()) {
            if (globalEffects.containsValue(effect)) continue;
            new EffectStartEvent<>(user, effect).setGamePlayerInitialize(true).callEvent();
        }
    }

    private Collection<EffectContainer> getSimilarContainers(User user, String texture) {
        return user.getEffects().values().stream()
                .filter(container -> container.getTexture().equals(texture))
                .toList();
    }

    public Optional<EffectContainer> getImminentContainer(Collection<EffectContainer> containerList) {
        var current = System.currentTimeMillis();
        return containerList.stream()
                .min(Comparator.comparing(c -> c.getStart() + c.getDuration() - current));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(EffectStartEvent<EffectContainer> event) {
        var gamePlayer = event.getGamePlayer();
        var effect = event.getStative();
        gamePlayer.getEffects().put(effect);

        var payload = new EffectsUpdatePayload(Collections.emptySet(), Set.of(effect));
        messageService.send(gamePlayer.getPlayer(), MessageChannel.EFFECT_UPDATE,
                payload, JsonMessageSerializer.class);
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(EffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var gamePlayer = event.getGamePlayer();
        var container = event.getStative();
        var effects = gamePlayer.getEffects().get(container.getEffectId());
        var maxAmount = container.getMaxAmount();

        event.setCancelled(maxAmount != -1 && effects.size() >= maxAmount);

        if (container.isRestoringDuration()) {
            var texture = container.getTexture();
            var similarContainers = getSimilarContainers(gamePlayer, texture);
            for (var similarContainer : similarContainers)
                similarContainer.resetTime();

            getImminentContainer(similarContainers).ifPresent(imminent -> {
                var payload = new EffectsUpdatePayload(Collections.emptySet(), Set.of(imminent));
                messageService.send(gamePlayer.getPlayer(), MessageChannel.EFFECT_UPDATE,
                        payload, JsonMessageSerializer.class);
            });
        }
    }

    public void startEffect(User gamePlayer, EffectContainer effect) {
        new EffectStartEvent<>(gamePlayer, effect).callEvent();
        log.info("Starting effect {} for player {}", effect, gamePlayer.getId());
    }

    public void stopEffect(User gamePlayer, EffectContainer effect) {
        if (!gamePlayer.getEffects().remove(effect)) return;

        var payload = new EffectsUpdatePayload(Set.of(effect.getId()), Collections.emptySet());
        messageService.send(gamePlayer.getPlayer(), MessageChannel.EFFECT_UPDATE,
                payload, JsonMessageSerializer.class);

        new EffectEndEvent<>(gamePlayer, effect).callEvent();
        log.info("Remove effect {} for player {}", effect.getEffectId(), gamePlayer.getId());
    }

    public void addGlobalEffect(EffectContainer effectContainer) {
        globalEffects.put(effectContainer.getEffectId(), effectContainer);
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            startEffect(gamePlayer, effectContainer);
        }
    }

    public void removeGlobalEffect(String effectId) {
        var effectContainer = globalEffects.remove(effectId);
        if (effectContainer == null) return;

        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            stopEffect(gamePlayer, effectContainer);
        }
    }

}
