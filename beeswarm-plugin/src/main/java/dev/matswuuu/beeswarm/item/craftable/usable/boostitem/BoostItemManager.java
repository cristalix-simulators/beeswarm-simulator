package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.event.user.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoostItemManager implements Listener {

    UserRepository userRepository;
    List<BoostItem> boostItems;

    public void send(User user, EffectContainer container) {
        var name = container.getEffect().getEffectName();
        var amount = user.getActiveEffects().get(name).getAmount();

        ModTransferManager.get().send("bss:add_effect", user,
                name,
                container.getTexture(),
                amount,
                container.getStart(),
                container.getEnd()
        );
    }

    public void execute(User user, Effect effect) {
        var effects = user.getActiveEffects();
        var name = effect.getEffectName();

        effects.compute(name, (_, v) ->
                v == null ? update(user, new EffectContainer(effect, name)) : update(user, v));
        send(user, effects.get(name));
    }

    public EffectContainer update(User user, EffectContainer container) {
        container.resetTime();

        var effect = container.getEffect();
        var amount = container.getAmount();
        if (amount < effect.getMax()) {
            container.setAmount(amount + 1);
            userRepository.changeStats(user, effect.getBuffs(), 1);
        }

        return container;
    }

    public void remove(User user, EffectContainer container) {
        var effect = container.getEffect();
        userRepository.changeStats(user, effect.getBuffs(), -1 * container.getAmount());

        var name = effect.getEffectName();
        user.getActiveEffects().remove(name);
        ModTransferManager.get().send("bss:remove_effect", user, name);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BoostItem boostItem)) return;

        var user = event.getGamePlayer();
        var effects = user.getActiveEffects();

        var stop = boostItem.getStop();
        for (var i : stop) {
            var container = effects.get(i);
            if (container != null) remove(user, container);
        }

        var itemName = boostItem.getName();
        for (var i : boostItems) {
            if (i.getStop().contains(itemName) &&
                    effects.containsKey(i.getName())) {
                MessageUtil.sendMessage(user, "beeswarm.boostitem.parallelusage");
                return;
            }
        }

        execute(user, boostItem);
        userRepository.changeItemAmount(user, boostItem, -1);
    }

    @EventHandler
    public void onUserEffectEnd(UserEffectEndEvent event) {
        var container = event.getEffectContainer();
        if (container.getClass() != EffectContainer.class) return;

        var user = event.getGamePlayer();

        remove(user, container);
    }

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();

        var effects = active.get(uuid);
        if (effects != null) {
            for (var e : effects.values())
                if (e.getClass() == EffectContainer.class) send(user, e);
        }
    }

}