package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldEffectManager {

    FieldService fieldService;

    public void execute(User user, Collection<Field> fields,
                        FieldEffect fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var userEffects = user.getEffects();
        if (userEffects.containsKey(effectName))
            for (var v : Set.copyOf(userEffects.get(effectName)))
                new EffectEndEvent<>(user, v).callEvent();

        for (var field : fields) {
            var container = (FieldEffectContainer) fieldBoostItem.getContainer(field.getName());
            new EffectStartEvent<>(user, container).callEvent();
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(EffectStartEvent<FieldEffectContainer> event) {
        var field = fieldService.getField(event.getStative().getField());
        var bb = field.getBoundingBox();
        var mid = bb.getMid();
        ModTransferManager.get().send(MessageChannel.FIELD_BOOST_ADD, event.getGamePlayer(),
                field.getWorld(), field.getName(), bb.getRadius(),
                mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserFieldEffectEnd(EffectEndEvent<FieldEffectContainer> event) {
        ModTransferManager.get().send(MessageChannel.FIELD_BOOST_REMOVE,
                event.getGamePlayer(), event.getStative().getField());
    }

}
