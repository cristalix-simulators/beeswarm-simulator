package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderService {

    BeeSwarmGamePlayerService playerService;
    StructureService structureService;
    
    public Blender getBlender(String structureName) {
        return structureService.getStructure(structureName);
    }

    public BlenderRecipe getCraftingItem(String structureName, String itemName) {
        return getBlender(structureName).getItems().stream()
                .filter(item -> item.getItemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

    public BlenderItem craft(User gamePlayer, BlenderRecipe item, long amount) {
        var gamePlayersItems = gamePlayer.getItems();
        var itemName = item.getItemName();
        var ingredients = item.getIngredients();

        for (var e : ingredients.entrySet()) {
            var i = gamePlayersItems.get(e.getKey());
            var has = i == null ? 0 : i.getAmount();
            if (e.getValue() * amount > has) {
                log.warn("{} doesn't have enough items to craft {}:{}. Probably cheater",
                        gamePlayer.getId(), itemName, amount);
                return null;
            }
        }

        playerService.addItems(gamePlayer, ingredients, (int) (-1 * amount));
        var blenderItem = new BlenderItem(itemName, amount);
        gamePlayer.setBlenderItem(blenderItem);

        log.info("Player {} start crafting item {}:{}",
                gamePlayer.getId(), itemName, amount);

        return blenderItem;
    }

    public void endCraft(User gamePlayer, String structureName, long done) {
        var blenderItem = gamePlayer.getBlenderItem();
        var itemName = blenderItem.getItemName();

        playerService.addItem(gamePlayer, itemName, done);

        var rest = blenderItem.getAmount() - done;
        if (rest > 0) {
            var craftingItem = getCraftingItem(structureName, itemName);
            playerService.addItems(gamePlayer, craftingItem.getIngredients(), (int) rest);
        }

        gamePlayer.setBlenderItem(null);
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.CRAFT_ITEM, itemName, done).callEvent();
        log.info("Player {} ended craft {}:{}", gamePlayer.getId(), itemName, done);
    }

    public void stopCraft(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();
        var itemName = blenderItem.getItemName();
        var craftingItem = getCraftingItem(structureName, itemName);
        var done = blenderItem.getTimeCompleted() / craftingItem.getCraftTime().toMillis();

        endCraft(gamePlayer, structureName, done);
        log.info("Player {} stopped craft {}:{}", gamePlayer.getId(), itemName, done);
    }

    public void speedCraft(User gamePlayer, String structureName) {
        var blenderItem = gamePlayer.getBlenderItem();
        if (blenderItem == null) return;

        var itemName = blenderItem.getItemName();
        var craftingItem = getCraftingItem(structureName, itemName);
        var done = blenderItem.getTimeCompleted() / craftingItem.getCraftTime().toMillis();
        var amount = blenderItem.getAmount();
        var ticket = gamePlayer.getItems().get(ItemName.TICKET);

        var required = amount - done;
        if (ticket == null || ticket.getAmount() < required) {
            I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_CHAT_STRUCTURE_BLENDER_NOT_ENOUGH_TICKETS, required);
            return;
        }

        playerService.addItem(gamePlayer, ItemName.TICKET, -required);
        endCraft(gamePlayer, structureName, amount);
        log.info("Player {} sped craft {}:{} using {} tickets",
                gamePlayer.getId(), itemName, amount, required);
    }

}
