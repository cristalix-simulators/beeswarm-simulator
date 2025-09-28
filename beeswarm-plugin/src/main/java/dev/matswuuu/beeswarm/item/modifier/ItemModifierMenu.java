package dev.matswuuu.beeswarm.item.modifier;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationMenuPayload;
import dev.matswuuu.beeswarm.item.modifier.payload.OpenItemModificationSelectionMenuPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemModifierMenu {

    MessageService messageService;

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
        var modifiers = gamePlayer.getItems().values().stream()
                .filter(item -> item instanceof ItemModifier)
                .toList();

        var payload = new OpenItemModificationMenuPayload(modifiableItem, modifiers);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.OPEN_ITEM_MODIFICATION_MENU,
                payload, JsonMessageSerializer.class);
    }

}
