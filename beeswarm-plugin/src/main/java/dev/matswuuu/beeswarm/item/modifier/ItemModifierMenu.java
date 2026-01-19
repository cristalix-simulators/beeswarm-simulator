package dev.matswuuu.beeswarm.item.modifier;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationMenuPayload;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationSelectionMenuPayload;
import dev.matswuuu.beeswarm.payload.item.change.OpenModifierChangeMenuPayload;
import dev.matswuuu.beeswarm.payload.item.modifier.OpenItemModifierUpgradeModalPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemModifierMenu {

    ItemService itemService;
    ItemModifierService itemModifierService;
    MessageService messageService;
    ItemModifierConfiguration modifierConfiguration;

    public ItemModifier getItemModifier(User gamePlayer, String modifierName) {
        var itemModifier = gamePlayer.<ItemModifier>getItem(modifierName);

        if (itemModifier == null) {
            for (var item : gamePlayer.getItems().values()) {
                if (!(item instanceof Modifiable modifiable)) continue;

                itemModifier = modifiable.getModifiers().values().stream()
                        .filter(modifier -> modifier.getName().equals(modifierName))
                        .findFirst()
                        .orElse(null);
                if (itemModifier != null) break;
            }
        }

        return itemModifier;
    }

    public void openSelection(User gamePlayer) {
        var equipment = new HashMap<EquipmentKey, AbstractItem>();
        for (var e : gamePlayer.getEquipment().entrySet()) {
            var item = gamePlayer.getItems().get(e.getValue());
            if (item == null) continue;
            equipment.put(e.getKey(), item);
        }

        var payload = new OpenItemModificationSelectionMenuPayload(equipment);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.OPEN_ITEM_MODIFICATION_SELECTION_MENU,
                payload, JsonMessageSerializer.class);
    }

    public void open(User gamePlayer, EquipmentKey part) {
        var modifiableItem = gamePlayer.getEquipment(part);
        var modifiers = gamePlayer.getItems(item -> item instanceof ItemModifier).values();
        var donateSlot = gamePlayer.getPurchasedDonateItems().contains("modifier-slot");

        var payload = new OpenItemModificationMenuPayload(modifiableItem, modifiers, donateSlot);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.OPEN_ITEM_MODIFICATION_MENU,
                payload, JsonMessageSerializer.class);
    }

    public void openChange(User gamePlayer) {
        var modifiers = List.copyOf(gamePlayer.<ItemModifier>getItems(item -> item instanceof ItemModifier).values());
        var changeReward = new HashMap<ModifierRarity, Collection<AbstractItem>>();
        for (var e : modifierConfiguration.getChangeReward().entrySet()) {
            var rarity = e.getKey();
            var items = e.getValue().entrySet().stream()
                    .map(v -> itemService.deserializeItem(v.getKey()).setAmount(v.getValue()))
                    .collect(Collectors.toSet());
            changeReward.put(rarity, items);
        }

        var payload = new OpenModifierChangeMenuPayload(modifiers, changeReward);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.OPEN_MODIFIER_CHANGE_MENU,
                payload, JsonMessageSerializer.class);
    }

    public void updateUpgradeModal(User gamePlayer, ItemModifier itemModifier) {
        var upgradeItems = itemModifierService.getUpgradeItems(itemModifier).entrySet().stream()
                .map(e -> itemService.deserializeItem(e.getKey()).setAmount(e.getValue()))
                .collect(Collectors.toSet());
        var upgradeHoney = itemModifierService.getUpgradeHoney(itemModifier);

        var enoughItems = new HashSet<String>();
        var canUpgrade = gamePlayer.getHoney() >= upgradeHoney;
        for (var e : itemModifierService.getUpgradeItems(itemModifier).entrySet()) {
            var item = gamePlayer.getItem(e.getKey());
            if (item == null || item.getAmount() < e.getValue()) {
                canUpgrade = false;
            } else {
                enoughItems.add(item.getName());
            }
        }

        var payload = new OpenItemModifierUpgradeModalPayload(
                upgradeItems, enoughItems, upgradeHoney, canUpgrade, itemModifier);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.OPEN_MODIFIER_UPGRADE_MODAL,
                payload, JsonMessageSerializer.class);
    }

}
