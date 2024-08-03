package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.effect.EffectManager;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.field.UserFieldEffectEndEvent;
import dev.matswuuu.beeswarm.field.Field;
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
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldEffectManager implements Listener {

    EffectManager effectManager;

    private void addParticles(User user, FieldEffectContainer container) {
        for (var field : container.getFields()) {
            var bb = field.getBoundingBox();
            var mid = bb.getMid();
            ModTransferManager.get().send("bss:field_boost_add", user, field.getWorld(), field.getName(),
                    bb.getRadius(), mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
        }
    }

//    private int getSimilar(Map<String, EffectContainer> userEffects, Field field) {
//        return userEffects.values().stream()
//                .filter(v -> v instanceof FieldEffectContainer fieldEffectContainer &&
//                        fieldEffectContainer.getFields().contains(field))
//                .findFirst()
//                .map(v -> v.getTextures().get(field.getName() + "_field"))
//                .orElse(0);
//    }

    public void execute(User user, Collection<Field> fields, FieldBoostItem fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var userEffects = effectManager.getUserEffects(user);
        if (userEffects.containsKey(effectName))
            new UserFieldEffectEndEvent(user, (FieldEffectContainer) userEffects.get(effectName)).callEvent();

//        var boostPercent = fieldBoostItem.getPercent();
//        var textures = fields.stream().collect(
//                Collectors.toMap(
//                        f -> f,
//                        f -> (int) boostPercent * 100 + getSimilar(userEffects, f)
//                )
//        );
        var container = new FieldEffectContainer(fieldBoostItem, fields);
        userEffects.put(effectName, container);

        var uuid = user.getId();
        for (var field : fields) {
            var fieldBoost = field.getActiveBoosts();
            fieldBoost.compute(uuid, (_, v) -> v == null ? new HashMap<>() : v)
                    .put(effectName, fieldBoostItem.getPercent());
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
    public void onUserFieldEffectEnd(UserFieldEffectEndEvent event) {
        var user = event.getGamePlayer();
        var container = event.getEffectContainer();
        var effectName = container.getEffect().getEffectId();

//        var textures = container.getTextures();
//        for (var v : effectManager.getUserEffects(user).values()) {
//            System.out.println(v);
//            var t = v.getTextures();
//            t.entrySet().stream()
//                    .filter(e -> textures.containsKey(e.getKey()))
//                    .forEach(e -> {
//                        System.out.println(e);
//                        var texture = e.getKey();
//                        t.put(texture, e.getValue() - textures.get(texture));
//                        ModTransferManager.get().send("bss:add_effect", user, List.of(v));
//                    });
//        }

        var uuid = user.getId();
        for (var field : container.getFields()) {
            var map = field.getActiveBoosts().get(uuid);
            map.remove(effectName);
            if (map.isEmpty()) ModTransferManager.get().send("bss:field_boost_rem", user, field.getName());
        }
    }

}
