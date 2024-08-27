package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.ModTransferChannel;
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
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldEffectManager implements Listener {

    FieldService fieldService;

    private void addParticles(User user, FieldEffectContainer effect) {
        var field = fieldService.getField(effect.getField());
        var bb = field.getBoundingBox();
        var mid = bb.getMid();
        ModTransferManager.get().send(ModTransferChannel.FIELD_BOOST_ADD, user, field.getWorld(), field.getName(),
                bb.getRadius(), mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
    }

    public void execute(User user, Collection<Field> fields, FieldBoostItem fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var userEffects = user.getEffects();
        if (userEffects.containsKey(effectName))
            for (var v : userEffects.get(effectName))
                new UserEffectEndEvent<>(user, Map.of(), 0, v).callEvent();

        for (var field : fields) {
            var container = (FieldEffectContainer) fieldBoostItem.getContainer(field.getName());
            container.setAmount((int) (fieldBoostItem.getPercent() * 100));
            new UserEffectStartEvent<>(user, Map.of(), 0, container).callEvent();
        }
    }

    @GenericEventHandler
    public void onUserEffectStart(UserEffectStartEvent<FieldEffectContainer> event) {
        addParticles(event.getGamePlayer(), event.getEffect());
    }

    @GenericEventHandler
    public void onUserFieldEffectEnd(UserEffectEndEvent<FieldEffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getEffect();
        ModTransferManager.get().send(ModTransferChannel.FIELD_BOOST_REMOVE, user, container.getField());
    }

}
