package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserEffectListener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        userEffects.entrySet().removeIf(e -> e.getValue().isEnded());
        for (var effect : userEffects.values())
            new UserEffectStartEvent<>(user, effect).setGamePlayerInitialize(true).callEvent();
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

    private Map<Stats, Float> getBuffs(Collection<EffectContainer> containerList) {
        var buffs = new HashMap<Stats, Float>();

        for (var container : containerList) {
            for (var e : container.getBuffs().entrySet())
                buffs.merge(e.getKey(), e.getValue(), Float::sum);

            if (container instanceof FieldEffectContainer fieldContainer)
                for (var e : fieldContainer.getFieldBuffs().entrySet())
                    buffs.merge(e.getKey(), e.getValue(), Float::sum);
        }

        return buffs;
    }

    public Optional<EffectContainer> getImminentContainer(Collection<EffectContainer> containerList) {
        var current = System.currentTimeMillis();
        return containerList.stream()
                .min(Comparator.comparing(c -> c.getStart() + c.getDuration() - current));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(UserEffectStartEvent<?> event) {
        var user = event.getGamePlayer();
        var container = event.getEffect();

        user.getEffects().put(container.getEffectId(), container);

        var texture = container.getTexture();
        var similarContainers = getSimilarContainers(user, texture);

        getImminentContainer(similarContainers).ifPresent(imminent ->
                ModTransferManager.get().send(ModTransferChannel.EFFECT_ADD, user,
                        texture,
                        imminent.getStart(),
                        imminent.getDuration(),
                        getLocalizedNames(similarContainers),
                        ItemUtil.getCharacteristics(getBuffs(similarContainers), true)
                )
        );
    }

    @GenericEventHandler(priority = EventPriority.HIGHEST)
    public void onUserEffectEnd(UserEffectEndEvent<?> event) {
        var user = event.getGamePlayer();
        var container = event.getEffect();

        var texture = container.getTexture();
        var similarContainers = getSimilarContainers(user, texture);

        getImminentContainer(similarContainers).ifPresent(imminent ->
                ModTransferManager.get().send(ModTransferChannel.EFFECT_REMOVE, user,
                        texture,
                        imminent.getStart(),
                        imminent.getDuration(),
                        getLocalizedNames(similarContainers),
                        ItemUtil.getCharacteristics(getBuffs(similarContainers), true)
                )
        );
        user.getEffects().remove(container);
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(UserEffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var user = event.getGamePlayer();
        var container = event.getEffect();
        var effects = user.getEffects().get(container.getEffectId());
        var maxAmount = container.getMaxAmount();

        event.setCancelled(effects != null && maxAmount != -1 && effects.size() > maxAmount);

        if (container.isRestoringDuration()) {
            var texture = container.getTexture();
            var similarContainers = getSimilarContainers(user, texture);
            for (var similarContainer : similarContainers)
                similarContainer.resetTime();

            getImminentContainer(similarContainers).ifPresent(imminent ->
                    ModTransferManager.get().send(ModTransferChannel.EFFECT_UPDATE, user,
                            texture,
                            imminent.getStart(),
                            imminent.getDuration()
                    )
            );
        }
    }

}
