package dev.matswuuu.simulator.beeswarm.blender;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.blender.config.BlenderConfig;
import dev.matswuuu.simulator.beeswarm.blender.config.BlenderRecipe;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The blender: a mechanism that crafts items out of ingredients over time, see {@link BlenderRecipe}.
 *
 * <p>A player runs at most one craft at a time, held by {@link BeeSwarmPlayer#getBlenderCraft()}.
 * Starting it pays every ingredient up front. It only progresses while the player is online, see
 * {@link BlenderCraft}. Finished items wait in the blender until claimed, and
 * a claim may take the finished ones while the rest keep crafting. A speedup finishes every
 * unfinished item at once, for {@code speedupPrice * ceil(unfinished / speedupQuantity)}.
 */
@Slf4j
public class BlenderService {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;
    private final ConfigSupplier<BlenderConfig> blenderConfig;

    public BlenderService(BeeSwarmPlayerService playerService,
                          GameObjectService gameObjectService,
                          ConfigSupplier<BlenderConfig> blenderConfig) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
        this.blenderConfig = blenderConfig;
    }

    /**
     * @return the recipes whose items are all configured game objects, in config order. A recipe
     * naming an unknown item is skipped with a warning
     */
    public List<BlenderRecipe> getRecipes() {
        return blenderConfig.get().getRecipes();
    }

    public Optional<BlenderRecipe> getRecipe(String itemName) {
        return blenderConfig.get().getRecipes().stream()
                .filter(recipe -> recipe.getItemName().equals(itemName))
                .findFirst();
    }

    /**
     * Prices finishing every unfinished item of the craft at once.
     *
     * @return the items to pay by name, empty if the craft is complete, or its recipe is gone or
     * cannot be sped up
     */
    public Map<String, BigNumber> getSpeedupPrice(BlenderCraft craft) {
        long now = System.currentTimeMillis();
        Optional<BlenderRecipe> recipe = getRecipe(craft.getItemName());
        if (recipe.isEmpty() || recipe.get().getSpeedupPrice().isEmpty() || craft.isComplete(now)) {
            return Map.of();
        }

        BigNumber batches = ceil(craft.getRemaining(now).divide(recipe.get().getSpeedupQuantity()));
        return multiply(recipe.get().getSpeedupPrice(), batches);
    }

    /**
     * Pays for and starts crafting {@code quantity} items of the recipe for {@code itemName},
     * notifying the player of the outcome. Nothing is paid if the craft is refused: the blender is
     * busy, the recipe does not exist, the quantity is below one or the player cannot pay.
     *
     * @param quantity rounded down to a whole number
     * @return whether the craft started
     */
    public boolean craft(BeeSwarmPlayer simulatorPlayer, String itemName, BigNumber quantity) {
        if (simulatorPlayer.getBlenderCraft() != null) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_BUSY);
            return false;
        }

        Optional<BlenderRecipe> recipe = getRecipe(itemName);
        if (recipe.isEmpty()) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_RECIPE_NOT_FOUND);
            return false;
        }

        BigNumber wholeQuantity = quantity == null ? BigNumber.ZERO : quantity.floor();
        if (wholeQuantity.lessThan(1)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_INVALID_QUANTITY);
            return false;
        }

        if (!pay(simulatorPlayer, multiply(recipe.get().getIngredients(), wholeQuantity))) {
            NotificationService.fail(simulatorPlayer, SimulatorI18n.COMMON_INSUFFICIENT_RESOURCES);
            return false;
        }

        long craftDurationMillis = recipe.get().getCraftDuration().toMillis();
        BlenderCraft craft = new BlenderCraft(itemName, wholeQuantity, craftDurationMillis, 0);
        // The player is online, so the clock runs from now
        craft.resume(System.currentTimeMillis());
        simulatorPlayer.setBlenderCraft(craft);

        GameObjectDefinition<?> definition = gameObjectService.requireDefinition(itemName);
        NotificationService.success(simulatorPlayer, SimulatorI18n.of(BeeSwarmI18n.BLENDER_NOTIFICATION_STARTED,
                definition.getDisplayName(), wholeQuantity.getFormatted()));
        log.info("Started blender craft. playerId={}, itemName={}, quantity={}, craftDurationMillis={}",
                simulatorPlayer.getId(), itemName, wholeQuantity, craftDurationMillis);
        return true;
    }

    /**
     * Pays for and finishes every unfinished item of the running craft at once, notifying the
     * player of the outcome. Nothing is paid if the speedup is refused.
     *
     * @param itemName the item of the craft the player saw, so a stale menu cannot speed up
     *                 another craft
     * @return whether the craft was sped up
     */
    public boolean speedup(BeeSwarmPlayer simulatorPlayer, String itemName) {
        BlenderCraft craft = simulatorPlayer.getBlenderCraft();
        if (craft == null || !craft.getItemName().equals(itemName)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_NOT_CRAFTING);
            return false;
        }

        long now = System.currentTimeMillis();
        if (craft.isComplete(now)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_ALREADY_COMPLETE);
            return false;
        }

        Map<String, BigNumber> price = getSpeedupPrice(craft);
        if (price.isEmpty()) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_SPEEDUP_UNAVAILABLE);
            return false;
        }

        BigNumber remaining = craft.getRemaining(now);
        if (!pay(simulatorPlayer, price)) {
            NotificationService.fail(simulatorPlayer, SimulatorI18n.COMMON_INSUFFICIENT_RESOURCES);
            return false;
        }

        craft.finish(now);
        NotificationService.success(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_SPED_UP);
        log.info("Sped up blender craft. playerId={}, itemName={}, remaining={}, price={}",
                simulatorPlayer.getId(), itemName, remaining, price);
        return true;
    }

    /**
     * Gives the player the finished items of the running craft, which keeps crafting the rest and
     * ends once none are left. Notifies the player of the outcome.
     *
     * <p>A countable item is given as one stack, so a full inventory gives nothing. Any other item
     * is given one by one, so a full inventory gives as many as fit; what is not given stays in the
     * blender.
     *
     * @param itemName the item of the craft the player saw, so a stale menu cannot claim another
     *                 craft
     * @return whether any item was given
     */
    public boolean claim(BeeSwarmPlayer simulatorPlayer, String itemName) {
        BlenderCraft craft = simulatorPlayer.getBlenderCraft();
        if (craft == null || !craft.getItemName().equals(itemName)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_NOT_CRAFTING);
            return false;
        }

        long now = System.currentTimeMillis();
        BigNumber crafted = craft.getCrafted(now);
        if (crafted.lessThan(1)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_NOTHING_READY);
            return false;
        }

        BigNumber given = give(simulatorPlayer, itemName, crafted);
        if (given.lessThan(1)) return false;

        craft.claim(given, now);
        if (craft.getQuantity().lessThan(1)) {
            simulatorPlayer.setBlenderCraft(null);
        }

        GameObjectDefinition<?> definition = gameObjectService.requireDefinition(itemName);
        NotificationService.success(simulatorPlayer, SimulatorI18n.of(BeeSwarmI18n.BLENDER_NOTIFICATION_CLAIMED,
                definition.getDisplayName(), given.getFormatted()));
        log.info("Claimed blender craft. playerId={}, itemName={}, given={}, left={}",
                simulatorPlayer.getId(), itemName, given, craft.getQuantity());
        return true;
    }

    /**
     * Cancels the unfinished items of the running craft and refunds their ingredients at the
     * recipe's current price, notifying the player of the outcome. The finished items stay in the
     * blender to be claimed; the craft ends if there are none.
     *
     * @param itemName the item of the craft the player saw, so a stale menu cannot cancel another
     *                 craft
     * @return whether anything was cancelled
     */
    public boolean cancel(BeeSwarmPlayer simulatorPlayer, String itemName) {
        BlenderCraft craft = simulatorPlayer.getBlenderCraft();
        if (craft == null || !craft.getItemName().equals(itemName)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_NOT_CRAFTING);
            return false;
        }

        long now = System.currentTimeMillis();
        if (craft.isComplete(now)) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_ALREADY_COMPLETE);
            return false;
        }

        Optional<BlenderRecipe> recipe = getRecipe(itemName);
        if (recipe.isEmpty()) {
            NotificationService.fail(simulatorPlayer, BeeSwarmI18n.BLENDER_NOTIFICATION_RECIPE_NOT_FOUND);
            return false;
        }

        BigNumber cancelled = craft.cancelRemaining(now);
        if (craft.getQuantity().lessThan(1)) {
            simulatorPlayer.setBlenderCraft(null);
        }

        Map<String, BigNumber> refund = multiply(recipe.get().getIngredients(), cancelled);
        refund.forEach((name, quantity) -> {
            if (!playerService.addItem(simulatorPlayer, createCountable(name, quantity))) {
                log.warn("Could not refund blender ingredient. playerId={}, name={}, quantity={}",
                        simulatorPlayer.getId(), name, quantity);
            }
        });

        GameObjectDefinition<?> definition = gameObjectService.requireDefinition(itemName);
        NotificationService.success(simulatorPlayer, SimulatorI18n.of(BeeSwarmI18n.BLENDER_NOTIFICATION_CANCELLED,
                definition.getDisplayName(), cancelled.getFormatted()));
        log.info("Cancelled blender craft. playerId={}, itemName={}, cancelled={}, left={}, refund={}",
                simulatorPlayer.getId(), itemName, cancelled, craft.getQuantity(), refund);
        return true;
    }

    /**
     * @return how many items were given
     */
    private BigNumber give(BeeSwarmPlayer simulatorPlayer, String itemName, BigNumber quantity) {
        GameObject item = gameObjectService.create(itemName);
        if (item instanceof CountableItem countableItem) {
            countableItem.setQuantity(quantity);
            return playerService.addItem(simulatorPlayer, item) ? quantity : BigNumber.ZERO;
        }

        long given = 0;
        long total = quantity.toLong();
        while (given < total) {
            GameObject single = given == 0 ? item : gameObjectService.create(itemName);
            if (!playerService.addItem(simulatorPlayer, single)) break;
            given++;
        }
        return new BigNumber(given);
    }

    /**
     * Takes the items if the player owns enough of every one of them, otherwise takes nothing.
     *
     * @return whether the items were taken
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean pay(BeeSwarmPlayer simulatorPlayer, Map<String, BigNumber> price) {
        List<Map.Entry<GameObject, BigNumber>> payment = new ArrayList<>();
        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        for (Map.Entry<String, BigNumber> entry : price.entrySet()) {
            GameObject owned = inventory.getItem(entry.getKey()).orElse(null);
            if (!(owned instanceof CountableItem countable) || countable.getQuantity().lessThan(entry.getValue())) {
                return false;
            }
            payment.add(Map.entry(owned, entry.getValue()));
        }

        for (Map.Entry<GameObject, BigNumber> entry : payment) {
            // Raw: the item is only known to be a countable GameObject at runtime, see ShopService#buy
            ((SimulatorPlayerService) playerService).takeItem(simulatorPlayer, entry.getKey(), entry.getValue());
        }
        return true;
    }

    /**
     * @return a new countable item, resources included, carrying the quantity
     * @throws IllegalStateException if the name is not a countable item
     */
    public GameObject createCountable(String name, BigNumber quantity) {
        GameObject gameObject = gameObjectService.create(name);
        if (!(gameObject instanceof CountableItem countableItem)) {
            throw new IllegalStateException("Blender item %s is not a countable item".formatted(name));
        }

        countableItem.setQuantity(quantity);
        return gameObject;
    }

    /**
     * @return a new item of the name for display, carrying the quantity if it is countable
     */
    public GameObject createItem(String name, BigNumber quantity) {
        GameObject gameObject = gameObjectService.create(name);
        if (gameObject instanceof CountableItem countableItem) {
            countableItem.setQuantity(quantity);
        }
        return gameObject;
    }

    /**
     * @return a new countable item per entry, carrying its quantity, in the map's order
     */
    public List<GameObject> createCountables(Map<String, BigNumber> items) {
        List<GameObject> countables = new ArrayList<>(items.size());
        items.forEach((name, quantity) -> countables.add(createCountable(name, quantity)));
        return countables;
    }

    /**
     * @return the player's own stack of the item, or a new one at zero quantity if they have none
     */
    public GameObject getOwned(BeeSwarmPlayer simulatorPlayer, String name) {
        return simulatorPlayer.getInventory().getItem(name)
                .orElseGet(() -> createCountable(name, BigNumber.ZERO));
    }

    private static Map<String, BigNumber> multiply(Map<String, BigNumber> items, BigNumber multiplier) {
        Map<String, BigNumber> result = new LinkedHashMap<>();
        items.forEach((name, quantity) -> result.put(name, quantity.multiply(multiplier)));
        return result;
    }

    private static BigNumber ceil(BigNumber value) {
        BigNumber floor = value.floor();
        return value.greaterThan(floor) ? floor.add(1) : floor;
    }

}
