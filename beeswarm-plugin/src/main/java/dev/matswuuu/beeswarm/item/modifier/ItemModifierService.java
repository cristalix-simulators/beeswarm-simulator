package dev.matswuuu.beeswarm.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemModifierService {

    BeeSwarmGamePlayerService playerService;
    StatService statService;
    ItemModifierConfiguration configuration;

    private ItemModifierDefinition getDefinition(String id) {
        var properties = configuration.getDefinition(id);
        if (properties == null) {
            throw new NullPointerException("Missing properties for id: %s".formatted(id));
        }
        return properties;
    }

    public ItemModifier createBaseModifier(String statModifierId, String name) {
        var properties = getDefinition(statModifierId);
        return properties.createBaseModifier(name);
    }

    public ItemModifier createModifier(String statModifierId) {
        var properties = getDefinition(statModifierId);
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

        new StativeEquippedEvent<>(gamePlayer, targetItem).callEvent();

        log.info("{} set item modifier {}, target item: {}, slot: {}",
                gamePlayer.getId(), modifier.getName(), targetItem.getName(), slotIndex);
    }

    public void removeItemModifier(User gamePlayer, int slotIndex, EquipableItem targetItem) {
        var modifiers = targetItem.getModifiers();
        if (!modifiers.containsKey(slotIndex)) return;

        // Remove previous stats
        new StativeUnequippedEvent<>(gamePlayer, targetItem).callEvent();

        var previousModifier = modifiers.remove(slotIndex);
        var items = gamePlayer.getItems();
        items.put(previousModifier.getName(), previousModifier);

        new StativeEquippedEvent<>(gamePlayer, targetItem).callEvent();

        log.info("{} removed item modifier {}, target item: {}, slot: {}",
                gamePlayer.getId(), previousModifier.getName(), targetItem.getName(), slotIndex);
    }

    public Map<String, Long> getUpgradeItems(ItemModifier itemModifier) {
        var rarity = itemModifier.getRarity();
        return configuration.getUpgradeItems().get(rarity);
    }

    public long getUpgradeHoney(ItemModifier itemModifier) {
        var rarity = itemModifier.getRarity();
        return configuration.getUpgradeHoney().get(rarity);
    }

    public void upgradeModifier(User gamePlayer, ItemModifier itemModifier) {
        if (itemModifier.getLevel() >= itemModifier.getMaxLevel()) return;

        var upgradeHoney = getUpgradeHoney(itemModifier);
        if (gamePlayer.getHoney() < upgradeHoney) return;

        var upgradeItems = getUpgradeItems(itemModifier);
        for (var e : upgradeItems.entrySet()) {
            var item = gamePlayer.getItem(e.getKey());
            if (item == null || item.getAmount() < e.getValue()) return;
        }

        Arrays.stream(EquipmentKey.values())
                .map(gamePlayer::<EquipableItem>getEquipment)
                .filter(equipment -> equipment != null && equipment.getModifiers().containsValue(itemModifier))
                .forEach(equipment -> statService.unequipStative(gamePlayer, equipment));

        playerService.addHoney(gamePlayer, -upgradeHoney);
        playerService.addItems(gamePlayer, upgradeItems, -1);
        itemModifier.setLevel(itemModifier.getLevel() + 1);

        Arrays.stream(EquipmentKey.values())
                .map(gamePlayer::<EquipableItem>getEquipment)
                .filter(equipment -> equipment != null && equipment.getModifiers().containsValue(itemModifier))
                .forEach(equipment -> statService.equipStative(gamePlayer, equipment));
    }

    public void exchangeModifiers(User gamePlayer, Collection<ItemModifier> modifiers) {
        var countMap = modifiers.stream()
                .map(ItemModifier::getRarity)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        for (var e : countMap.entrySet()) {
            var rarity = e.getKey();
            var count = e.getValue();
            var items = configuration.getChangeReward().get(rarity);

            for (var e2 : items.entrySet()) {
                var itemName = e2.getKey();
                var amount = e2.getValue() * count;
                playerService.addItem(gamePlayer, itemName, amount);
            }
        }

        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, I18N.BEESWARM_CHAT_ITEM_CHANGED_MODIFIERS);
    }

}
