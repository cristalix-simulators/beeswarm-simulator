package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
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
    StatService statService;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void updateGlobalEffects() {
        globalEffects.entrySet().removeIf(e -> e.getValue().isEnded());
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        userEffects.entrySet().removeIf(e -> e.getValue().isEnded());
        for (var effect : userEffects.values())
            new EffectStartEvent<>(user, effect).setGamePlayerInitialize(true).callEvent();
    }

    private Collection<EffectContainer> getSimilarContainers(User user, String texture) {
        return user.getEffects().values().stream()
                .filter(container -> container.getTexture().equals(texture))
                .toList();
    }

    private Collection<String> getLocalizedNames(Collection<EffectContainer> containerList) {
        return containerList.stream()
                .map(EffectContainer::getLocalizedName)
                .collect(Collectors.toSet());
    }

    private Map<String, Stat> getBuffs(Collection<EffectContainer> containerList) {
        var buffs = new HashMap<String, Stat>();

        for (var container : containerList) {
            for (var e : container.getBuffs().entrySet()) {
                var statName = e.getKey();
                var stat = e.getValue();
                buffs.computeIfAbsent(statName, _ -> stat.copy().setValue(0)).sum(stat.getValue());
            }

            if (container instanceof FieldEffectContainer fieldContainer) {
                for (var e : fieldContainer.getFieldBuffs().entrySet()) {
                    var statName = e.getKey();
                    var stat = e.getValue();
                    buffs.computeIfAbsent(statName, _ -> stat.copy().setValue(0)).sum(stat.getValue());
                }
            }
        }

        return buffs;
    }

    public Optional<EffectContainer> getImminentContainer(Collection<EffectContainer> containerList) {
        var current = System.currentTimeMillis();
        return containerList.stream()
                .min(Comparator.comparing(c -> c.getStart() + c.getDuration() - current));
    }

    private void updateEffect(User user, EffectContainer container, String channel) {
        var texture = container.getTexture();
        var similarContainers = getSimilarContainers(user, texture);

        var imminent = getImminentContainer(similarContainers).orElse(container);
        ModTransferManager.get().send(channel, user,
                texture,
                imminent.getStart(),
                imminent.getDuration(),
                getLocalizedNames(similarContainers),
                StatUtil.getLocalized(getBuffs(similarContainers))
        );
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(EffectStartEvent<EffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getStative();

        user.getEffects().put(container);
        updateEffect(user, container, MessageChannel.EFFECT_ADD);
    }

    public void removeEffect(User gamePlayer, EffectContainer effectContainer) {
        log.info("Remove effect {} for player {}", effectContainer, gamePlayer.getId());

        gamePlayer.getEffects().remove(effectContainer);
        updateEffect(gamePlayer, effectContainer, MessageChannel.EFFECT_REMOVE);

        new EffectEndEvent<>(gamePlayer, effectContainer).callEvent();
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(EffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var user = event.getGamePlayer();
        var container = event.getStative();
        var effects = user.getEffects().get(container.getEffectId());
        var maxAmount = container.getMaxAmount();

        event.setCancelled(maxAmount != -1 && effects.size() >= maxAmount);

        if (container.isRestoringDuration()) {
            var texture = container.getTexture();
            var similarContainers = getSimilarContainers(user, texture);
            for (var similarContainer : similarContainers)
                similarContainer.resetTime();

            getImminentContainer(similarContainers).ifPresent(imminent ->
                    ModTransferManager.get().send(MessageChannel.EFFECT_UPDATE, user,
                            texture,
                            imminent.getStart(),
                            imminent.getDuration()
                    )
            );
        }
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

    public void startEffect(User gamePlayer, EffectContainer effectContainer) {
        new EffectStartEvent<>(gamePlayer, effectContainer).callEvent();
    }

    public void stopEffect(User gamePlayer, EffectContainer effectContainer) {
        new EffectEndEvent<>(gamePlayer, effectContainer).callEvent();
    }

}
