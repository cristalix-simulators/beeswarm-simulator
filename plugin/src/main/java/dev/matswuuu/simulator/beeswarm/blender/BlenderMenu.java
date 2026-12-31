package dev.matswuuu.simulator.beeswarm.blender;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.blender.config.BlenderRecipe;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Opens the client's blender menu: every recipe, the player's running craft and their balance of
 * every item either of them costs. Sent again after every craft, speedup and claim to refresh it.
 */
public class BlenderMenu {

    private final MessageService messageService;
    private final BlenderService blenderService;

    public BlenderMenu(MessageService messageService, BlenderService blenderService) {
        this.messageService = messageService;
        this.blenderService = blenderService;
    }

    public void open(BeeSwarmPlayer simulatorPlayer) {
        Set<String> balanceNames = new LinkedHashSet<>();

        List<BlenderRecipeData> recipes = new ArrayList<>();
        for (BlenderRecipe recipe : blenderService.getRecipes()) {
            recipes.add(new BlenderRecipeData(
                    recipe.getItemName(),
                    blenderService.createItem(recipe.getItemName(), new BigNumber(1)),
                    recipe.getCraftDuration().toMillis(),
                    blenderService.createCountables(recipe.getIngredients()),
                    blenderService.createCountables(recipe.getSpeedupPrice()),
                    recipe.getSpeedupQuantity()
            ));
            balanceNames.addAll(recipe.getIngredients().keySet());
            balanceNames.addAll(recipe.getSpeedupPrice().keySet());
        }

        BlenderCraftData craftData = null;
        BlenderCraft craft = simulatorPlayer.getBlenderCraft();
        if (craft != null) {
            long now = System.currentTimeMillis();
            Map<String, BigNumber> speedupPrice = blenderService.getSpeedupPrice(craft);
            balanceNames.addAll(speedupPrice.keySet());
            craftData = new BlenderCraftData(
                    craft.getItemName(),
                    blenderService.createItem(craft.getItemName(), craft.getQuantity()),
                    craft.getQuantity(),
                    craft.getCraftDurationMillis(),
                    craft.getElapsedMillis(now),
                    craft.isComplete(now),
                    blenderService.createCountables(speedupPrice)
            );
        }

        List<GameObject> balance = new ArrayList<>(balanceNames.size());
        for (String name : balanceNames) {
            balance.add(blenderService.getOwned(simulatorPlayer, name));
        }

        var payload = new OpenBlenderMenuPayload(recipes, balance, craftData);
        messageService.send(simulatorPlayer.getPlayer(), OpenBlenderMenuPayload.CHANNEL, payload);
    }

}
