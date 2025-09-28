package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structure.blender.payload.OpenBlenderChoiceMenuPayload;
import dev.matswuuu.beeswarm.structure.blender.payload.OpenBlenderCraftingMenuPayload;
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
public class BlenderMenu {

    BlenderService blenderService;
    ItemService itemService;
    MessageService messageService;

    private void openChoiceScreen(User gamePlayer, String structureName) {
        var recipes = blenderService.getBlender(structureName).getItems();
        var craftingItems = recipes.stream()
                .map(recipe -> itemService.deserializeItem(recipe.getItemName()))
                .collect(Collectors.toMap(AbstractItem::getName, v -> v));
        var playerItems = gamePlayer.getItems().entrySet().stream()
                .map(e -> Map.entry(e.getKey(), e.getValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        var payload = new OpenBlenderChoiceMenuPayload(structureName, recipes, craftingItems, playerItems);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.BLENDER_OPEN_CHOICE_SCREEN,
                payload, JsonMessageSerializer.class);
    }

    private void openCraftingScreen(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();
        var itemName = blenderItem.getItemName();
        var craftingItem = blenderService.getCraftingItem(structureName, itemName);
        var payload = new OpenBlenderCraftingMenuPayload(structureName, blenderItem, craftingItem);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.BLENDER_OPEN_CRAFTING_SCREEN,
                payload, JsonMessageSerializer.class);
    }

    public void open(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();

        if (blenderItem == null) {
            openChoiceScreen(gamePlayer, structureName);
        } else {
            var craftingItem = blenderService.getCraftingItem(
                    structureName, blenderItem.getItemName());
            if (blenderItem.isEnded(craftingItem.getCraftTime().toMillis())) {
                blenderService.endCraft(gamePlayer, structureName, blenderItem.getAmount());
                openChoiceScreen(gamePlayer, structureName);
            } else {
                openCraftingScreen(gamePlayer, structureName);
            }
        }
    }

}
