package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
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
public class FieldEffectManager {

    FieldService fieldService;

    public void execute(User user, Collection<Field> fields,
                        FieldEffect fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var userEffects = user.getEffects();
        if (userEffects.containsKey(effectName))
            for (var v : Set.copyOf(userEffects.get(effectName)))
                new UserEffectEndEvent<>(user, Map.of(), 0, v).callEvent();

        for (var field : fields) {
            var container = (FieldEffectContainer) fieldBoostItem.getContainer(field.getName());
            new UserEffectStartEvent<>(user, Map.of(), 0, container).callEvent();
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(UserEffectStartEvent<FieldEffectContainer> event) {
        var field = fieldService.getField(event.getEffect().getField());
        var bb = field.getBoundingBox();
        var mid = bb.getMid();
        ModTransferManager.get().send(ModTransferChannel.FIELD_BOOST_ADD, event.getGamePlayer(),
                field.getWorld(), field.getName(), bb.getRadius(),
                mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserFieldEffectEnd(UserEffectEndEvent<FieldEffectContainer> event) {
        ModTransferManager.get().send(ModTransferChannel.FIELD_BOOST_REMOVE,
                event.getGamePlayer(), event.getEffect().getField());
    }

}
