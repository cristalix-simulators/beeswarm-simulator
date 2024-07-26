package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectUpdateEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EffectManager implements Listener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        ModTransferManager.get().send("bss:add_effect", user, user.getActiveEffects().values());
    }

    public EffectContainer updateEffect(User user, EffectContainer container) {
        container.resetTime();

        var effect = container.getEffect();
        var amount = container.getAmount();
        if (amount < effect.getMax()) {
            container.setAmount(amount + 1);
            new UserEffectUpdateEvent<>(user, container).callEvent();
        }

        return container;
    }

    @EventHandler
    public void onUserEffectStart(UserEffectStartEvent event) {
        var user = event.getGamePlayer();
        var effect = event.getEffect();
        var name = effect.getEffectId();
        var container = user.getActiveEffects().compute(name, (_, v) ->
                v == null ? updateEffect(user, new EffectContainer(name, effect)) : updateEffect(user, v));

        ModTransferManager.get().send("bss:add_effect", user, List.of(container));
    }

    @EventHandler
    public void onUserEffectEnd(UserEffectEndEvent<?> event) {
        var user = event.getGamePlayer();
        var container = event.getEffectContainer();
        var name = container.getName();

        user.getActiveEffects().remove(name);
        ModTransferManager.get().send("bss:remove_effect", user, container.getTextures());
    }

}
