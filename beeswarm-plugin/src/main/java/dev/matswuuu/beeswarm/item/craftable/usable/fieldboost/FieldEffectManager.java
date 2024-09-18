package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.effect.FieldEffect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldEffectManager {

    FieldService fieldService;

    private void addParticles(User user, FieldEffectContainer effect) {
        var field = fieldService.getField(effect.getField());
        var bb = field.getBoundingBox();
        var mid = bb.getMid();
        ModTransferManager.get().send(ModTransferChannel.FIELD_BOOST_ADD, user, field.getWorld(), field.getName(),
                bb.getRadius(), mid.getBlockX(), mid.getBlockY(), mid.getBlockZ());
    }

    public void execute(User user, Collection<Field> fields,
                        FieldEffect fieldBoostItem) {
        var effectName = fieldBoostItem.getEffectId();

        var userEffects = user.getEffects();
        if (userEffects.containsKey(effectName))
            for (var v : userEffects.get(effectName))
                new UserEffectEndEvent<>(user, Map.of(), 0, v).callEvent();

        for (var field : fields) {
            var container = (FieldEffectContainer) fieldBoostItem.getContainer(field.getName());
            new UserEffectStartEvent<>(user, Map.of(), 0, container).callEvent();
        }
    }

    private void updateEffect(User user, FieldEffectContainer container) {
        var texture = container.getTexture();
        var sameContainers = user.getEffects().values().stream()
                .filter(c -> c instanceof FieldEffectContainer && c.getTexture().equals(texture))
                .map(c -> (FieldEffectContainer) c)
                .toList();

        var localizedNames = sameContainers.stream()
                .map(EffectContainer::getLocalizedName)
                .toList();

        var buffs = new HashMap<Stats, Double>();
        for (var c : sameContainers) {
            for (var e : c.getFieldBuffs().entrySet())
                buffs.merge(e.getKey(), e.getValue(), Double::sum);
        }

        user.getEffects().get(container.getEffectId());
        ModTransferManager.get().send(ModTransferChannel.FIELD_EFFECT_UPDATE, user,
                texture,
                localizedNames,
                ItemUtil.getCharacteristics(buffs, true),
                container.getStart()
        );
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEffectStart(UserEffectStartEvent<FieldEffectContainer> event) {
        var user = event.getGamePlayer();
        var container = event.getEffect();
        addParticles(user, container);
        updateEffect(user, container);
    }

    @GenericEventHandler
    public void onUserFieldEffectEnd(UserEffectEndEvent<FieldEffectContainer> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var container = event.getEffect();
        updateEffect(user, container);

        user.getEffects().remove(container.getEffectId());
        ModTransferManager.get()
                .send(ModTransferChannel.EFFECT_REMOVE, user, container.getTexture())
                .send(ModTransferChannel.FIELD_BOOST_REMOVE, user, container.getField());
    }

}
