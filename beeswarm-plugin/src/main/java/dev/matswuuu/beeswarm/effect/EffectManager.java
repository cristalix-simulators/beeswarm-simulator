package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EffectManager implements Listener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();

        if (!userEffects.isEmpty()) {
            var iterator = userEffects.entrySet().iterator();
            while (iterator.hasNext()) {
                var containers = iterator.next().getValue();
                containers.removeIf(EffectContainer::isEnded);

                if (containers.isEmpty()) {
                    iterator.remove();
                } else {
                    for (var c : containers)
                        new UserEffectEndEvent<>(user, c).callEvent();
                }
            }
        }
    }

    @GenericEventHandler
    public void onUserEffectStart(UserEffectStartEvent<?> event) {
        var user = event.getGamePlayer();
        var container = event.getEffectContainer();
        ModTransferManager.get().send("bss:add_effect", user, List.of(container));
    }

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onUserEffectEnd(UserEffectEndEvent<?> event) {
        var user = event.getGamePlayer();
        var container = event.getEffectContainer();
        var name = container.getId();

        user.getEffects().remove(name);
        ModTransferManager.get().send("bss:remove_effect", user, container.getTextures());
    }

    @GenericEventHandler
    public void onUserStackableEffectStart(UserEffectStartEvent<StackableEffectContainer> event) {
        var user = event.getGamePlayer();
        var userEffects = user.getEffects();
        var container = event.getEffectContainer();
        var effectId = container.getId();

        if (userEffects.containsKey(effectId))
            container = (StackableEffectContainer) userEffects.get(effectId).getFirst();

        container.resetTime();
        var amount = container.getAmount();
        if (amount < container.getMax()) container.setAmount(amount + 1);
    }

}
