package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.user.data.User;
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

    @GenericEventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onUserEffectStart(UserEffectStartEvent<?> event) {
        var user = event.getGamePlayer();
        var effect = event.getEffect();

        if (!event.isCancelled())
            user.getEffects().put(effect.getEffectId(), effect);

        ModTransferManager.get().send(ModTransferChannel.EFFECT_ADD,
                user, List.of(effect));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectEnd(UserEffectEndEvent<?> event) {
        var user = event.getGamePlayer();
        var effect = event.getEffect();

        user.getEffects().remove(effect.getEffectId());
        ModTransferManager.get().send(ModTransferChannel.EFFECT_REMOVE,
                user, effect.getTexture());
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(UserEffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var userEffects = event.getGamePlayer().getEffects();
        var effect = event.getEffect();

        var effects = userEffects.get(effect.getEffectId());
        var maxAmount = effect.getMaxAmount();
        event.setCancelled(effects != null && maxAmount != -1 && effects.size() >= maxAmount);
    }

}
