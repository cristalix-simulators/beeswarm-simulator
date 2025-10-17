package dev.matswuuu.beeswarm.item.modifier;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierProperties;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemModifierService {

    ItemModifierConfiguration configuration;

    private ItemModifierProperties<?> getProperties(String id) {
        var properties = configuration.getProperties(id);
        if (properties == null) {
            throw new NullPointerException("Missing properties for id: %s".formatted(id));
        }
        return properties;
    }

    public ItemModifier createBaseModifier(String statModifierId, String name) {
        var properties = getProperties(statModifierId);
        return properties.createBaseModifier(name);
    }

    public ItemModifier createModifier(String statModifierId) {
        var properties = getProperties(statModifierId);
        var name = RandomStringUtils.random(32, true, true);
        return properties.createModifier(name);
    }

    public void setItemModifier(User gamePlayer, int slotIndex,
                                EquipableItem targetItem, ItemModifier modifier) {
        var items = gamePlayer.getItems();

        // Remove previous stats
        new StativeUnequippedEvent<>(gamePlayer, targetItem).callEvent();

        var modifiers = targetItem.getModifiers();
        var previousModifier = modifiers.put(slotIndex, modifier);

        items.remove(modifier.getName());
        if (previousModifier != null) {
            items.put(previousModifier.getName(), previousModifier);
        }

        log.info("{} set item modifier {}, target item: {}, slot: {}",
                gamePlayer.getId(), modifier.getName(), targetItem.getName(), slotIndex);

        new StativeEquippedEvent<>(gamePlayer, targetItem).callEvent();
    }

    public void removeItemModifier(User gamePlayer, int slotIndex, EquipableItem targetItem) {
        var modifiers = targetItem.getModifiers();
        if (!modifiers.containsKey(slotIndex)) return;

        // Remove previous stats
        new StativeUnequippedEvent<>(gamePlayer, targetItem).callEvent();

        var previousModifier = modifiers.remove(slotIndex);
        var items = gamePlayer.getItems();
        items.put(previousModifier.getName(), previousModifier);

        log.info("{} removed item modifier {}, target item: {}, slot: {}",
                gamePlayer.getId(), previousModifier.getName(), targetItem.getName(), slotIndex);

        new StativeEquippedEvent<>(gamePlayer, targetItem).callEvent();
    }

}
