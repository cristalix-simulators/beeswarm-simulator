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

    @Getter
    Map<UUID, Map<String, EffectContainer>> active = new HashMap<>();
    UserRepository userRepository;
    List<BoostItem> boostItems;

    public Map<String, EffectContainer> getUserEffects(User user) {
        var uuid = user.getId();
        active.putIfAbsent(uuid, new LinkedHashMap<>());

        return active.get(uuid);
    }

    public void send(User user, EffectContainer container) {
        var name = container.getEffect().getEffectName();
        var amount = getUserEffects(user).get(name).getAmount();
//
//        new AdvancedModTransfer()
//                .writeString(name)
//                .writeString(container.getTexture())
//                .writeInt(amount)
//                .writeLong(container.getStart())
//                .writeLong(container.getEnd())
//                .send("bss:add_effect", user);
    }

    public void execute(User user, Effect effect) {
        var effects = getUserEffects(user);
        var name = effect.getEffectName();

        effects.putIfAbsent(name, new EffectContainer(effect, name));
        effects.computeIfPresent(name, (_, v) -> update(user, v));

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
        getUserEffects(user).remove(name);
//
//        new AdvancedModTransfer()
//                .writeString(name)
//                .send("bss:remove_effect", user);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BoostItem boostItem)) return;

        var user = event.getGamePlayer();
        var effects = getUserEffects(user);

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