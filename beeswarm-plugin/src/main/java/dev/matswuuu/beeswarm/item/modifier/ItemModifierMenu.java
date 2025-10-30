package dev.matswuuu.beeswarm.item.modifier;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationMenuPayload;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationSelectionMenuPayload;
import dev.matswuuu.beeswarm.payload.item.change.OpenModifierChangeMenuPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemModifierMenu {

    ItemService itemService;
    MessageService messageService;
    ItemModifierConfiguration modifierConfiguration;

    public void openSelection(User gamePlayer) {
        var equipment = gamePlayer.getEquipment().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        e -> gamePlayer.getItems().get(e.getValue())));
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
        var modifiers = gamePlayer.<ItemModifier>getItems(item -> item instanceof ItemModifier).values();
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

}
