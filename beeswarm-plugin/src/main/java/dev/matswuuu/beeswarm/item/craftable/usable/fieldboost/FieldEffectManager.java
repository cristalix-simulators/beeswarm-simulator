package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.EffectManager;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.field.Field;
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

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldEffectManager implements Listener {

    EffectManager effectManager;

    private void addParticles(User user, FieldEffectContainer container) {
        for (var field : container.getFields()) {
            var bb = field.getBb();
            var mid = bb.getMid();
            ModTransferManager.get().send("bss:field_boost_add", user, field.getWorld(), field.getName(),
                    bb.getRadius(), mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
        }
    }

    public void execute(User user, Collection<Field> fields, FieldBoostItem fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var effects = effectManager.getUserEffects(user);
        if (effects.containsKey(effectName))
            new UserEffectEndEvent<>(user, effects.get(effectName));

        var container = new FieldEffectContainer(fieldBoostItem, fields);
        container.setAmount((int) (fieldBoostItem.getPercent() * 100));
        effects.put(effectName, container);

        for (var field : fields) {
            var fieldBoost = field.getActiveBoosts();
            var uuid = user.getId();
            fieldBoost.putIfAbsent(uuid, new HashMap<>());
            fieldBoost.get(uuid).put(effectName, fieldBoostItem.getPercent());
        }

        ModTransferManager.get().send("bss:add_effect", user, List.of(container));
        addParticles(user, container);
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var v : effectManager.getUserEffects(user).values())
            if (v instanceof FieldEffectContainer container) addParticles(user, container);
    }

    @GenericEventHandler
    public void onUserEffectEnd(UserEffectEndEvent<FieldEffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getEffectContainer();
        var effectId = container.getEffect().getEffectId();

        effectManager.getUserEffects(user).remove(effectId);

        var uuid = user.getId();
        for (var field : container.getFields()) {
            var map = field.getActiveBoosts().get(uuid);
            map.remove(effectId);
            if (map.isEmpty()) ModTransferManager.get().send("bss:field_boost_rem", user, field.getName());
        }
    }

}
