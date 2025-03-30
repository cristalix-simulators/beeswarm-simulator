package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserEffectListener {

    StatService statService;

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

    private Map<String, Float> getBuffs(Collection<EffectContainer> containerList) {
        var buffs = new HashMap<String, Float>();

        for (var container : containerList) {
            for (var e : container.getBuffs().entrySet()) {
                buffs.merge(e.getKey(), e.getValue(), Float::sum);
            }

            if (container instanceof FieldEffectContainer fieldContainer) {
                for (var e : fieldContainer.getFieldBuffs().entrySet()) {
                    buffs.merge(e.getKey(), e.getValue(), Float::sum);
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
                statService.getCharacteristics(getBuffs(similarContainers), true)
        );
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(EffectStartEvent<EffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getStative();

        user.getEffects().put(container.getEffectId(), container);
        updateEffect(user, container, MessageChannel.EFFECT_ADD);
    }

    @GenericEventHandler(priority = EventPriority.HIGHEST)
    public void onUserEffectEnd(EffectEndEvent<EffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getStative();

        user.getEffects().remove(container);
        updateEffect(user, container, MessageChannel.EFFECT_REMOVE);
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(EffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var user = event.getGamePlayer();
        var container = event.getStative();
        var effects = user.getEffects().get(container.getEffectId());
        var maxAmount = container.getMaxAmount();

        event.setCancelled(effects != null && maxAmount != -1 && effects.size() >= maxAmount);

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

}
