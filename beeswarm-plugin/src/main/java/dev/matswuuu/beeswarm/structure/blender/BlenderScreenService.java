package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderScreenService {

    BlenderService blenderService;

    private void openChoiceScreen(User gamePlayer, String structureName) {
        var items = blenderService.getBlender(structureName).getItems();
        ModTransferManager.get().send(
                MessageChannel.BLENDER_OPEN_CHOICE_SCREEN, gamePlayer, structureName, items);
    }

    private void openCraftingScreen(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();
        var itemName = blenderItem.getItemName();
        var amount = blenderItem.getAmount();
        var startTime = blenderItem.getTimeStarted();
        var craftingItem = blenderService.getCraftingItem(structureName, itemName);
        var itemCraftingTime = craftingItem.craftTime().toMillis();

        ModTransferManager.get().send(MessageChannel.BLENDER_OPEN_CRAFTING_SCREEN, gamePlayer,
                structureName, itemName, amount, startTime, itemCraftingTime);
    }

    public void open(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();

        if (blenderItem == null) {
            openChoiceScreen(gamePlayer, structureName);
        } else {
            var craftingItem = blenderService.getCraftingItem(
                    structureName, blenderItem.getItemName());
            if (blenderItem.isEnded(craftingItem.craftTime().toMillis())) {
                blenderService.endCraft(gamePlayer, structureName, blenderItem.getAmount());
                openChoiceScreen(gamePlayer, structureName);
            } else {
                openCraftingScreen(gamePlayer, structureName);
            }
        }
    }

}
