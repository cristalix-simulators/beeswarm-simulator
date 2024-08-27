package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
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
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserEffectListener implements Listener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        userEffects.entrySet().removeIf(e -> e.getValue().isEnded());
        for (var effect : userEffects.values())
            new UserEffectStartEvent<>(user, effect).setGamePlayerInitialize(true).callEvent();
    }

    @GenericEventHandler
    public void onUserEffectStart(UserEffectStartEvent<?> event) {
        var user = event.getGamePlayer();
        var effect = event.getEffect();

        user.getEffects().put(effect.getEffectId(), effect);
        ModTransferManager.get().send(ModTransferChannel.EFFECT_ADD, user, List.of(effect));
    }

    @GenericEventHandler
    public void onUserEffectEnd(UserEffectEndEvent<?> event) {
        var user = event.getGamePlayer();
        var effect = event.getEffect();

        user.getEffects().remove(effect.getEffectId());
        ModTransferManager.get().send(ModTransferChannel.EFFECT_REMOVE, user, effect.getTexture(),
                effect instanceof StackableEffectContainer stackableEffect ? stackableEffect.getAmount() : 1);
    }

    private void updateStackableEffect(StackableEffectContainer effect) {
        effect.resetTime();

        var amount = effect.getAmount();
        var maxAmount = effect.getMaxAmount();
        if (amount < maxAmount || maxAmount == -1)
            effect.setAmount(amount + 1);
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(UserEffectStartEvent<StackableEffectContainer> event) {
        if (event.isGamePlayerInitialize()) return;

        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        var effect = event.getEffect();
        var effectId = effect.getEffectId();

        if (userEffects.containsKey(effectId)) {
            var texture = effect.getTexture();
            for (var v : userEffects.get(effectId))
                if (v.getTexture().equals(texture) && !(v instanceof FieldEffectContainer)) {
                    updateStackableEffect((StackableEffectContainer) v);
                    return;
                }
        } else {
            updateStackableEffect(effect);
        }
    }

}
