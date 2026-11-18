package dev.matswuuu.simulator.beeswarm.blender;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.element.CompoundDisplay;
import dev.matswuuu.simulator.element.ResourceLayout;
import dev.matswuuu.simulator.element.block.BlockElement;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.element.amount.AmountInput;
import dev.matswuuu.simulator.element.scroll.LazyVerticalScroll;
import dev.matswuuu.simulator.element.tooltip.Tooltip;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The blender: the recipes on the left, the selected recipe with its ingredients and the amount to
 * craft on the right, and the running craft below with its progress, speedup and claim buttons.
 *
 * <p>Every action is sent to the server, which answers with a fresh {@link OpenBlenderMenuPayload}.
 * The craft progress advances locally between those, from the elapsed time the server sent.
 */
public class BlenderMenu extends AbstractMenu {

    private static final V3 ITEM_SIZE = new V3(68, 68);
    private static final int COLUMNS = 5;
    private static final int ROWS = 7;
    private static final double RIGHT_X = 380;
    private static final double CRAFT_ICON = 48;
    private static final double BUTTON_Y = 38;

    private final LazyVerticalScroll recipeScroll;
    private final double width;

    private final CompoundDisplay recipeDisplay;
    private final Text recipeNameText;
    private final Text recipeDurationText;
    private final ResourceLayout ingredientsLayout;
    private final BlockElement<Container> speedupBlock;
    private final ResourceLayout recipeSpeedupLayout;
    private final AmountInput amountInput;
    private final Text totalDurationText;
    private final Button craftButton;

    private final Text idleText;
    private final VerticalLayout craftLayout;
    private final CompoundDisplay craftDisplay;
    private final Text craftNameText;
    private final ProgressBar craftProgressBar;
    private final ResourceLayout craftSpeedupLayout;
    private final Text craftSpeedupText;
    private final Button speedupButton;
    private final Button claimButton;

    private List<GameObject> balance = Collections.emptyList();
    private Recipe selected;
    private Button selectedElement;

    private BlenderCraftData craft;
    /**
     * The client's epoch millis {@link #craft} was received at, what its elapsed time counts from.
     */
    private long craftReceivedAt;
    private String craftProgressKey;
    private boolean waitingForServer;

    public BlenderMenu() {
        this.recipeScroll = new LazyVerticalScroll()
                .setEmptyText(BeeSwarmI18n.BLENDER_MENU_RECIPES_EMPTY)
                .setElementSize(ITEM_SIZE)
                .setGrid(COLUMNS, ROWS)
                .setSpacing(8);
        recipeScroll.setHasMoreData(() -> false);
        AbstractElement<?> recipesBlock = AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_RECIPES, recipeScroll.getSizeX(), recipeScroll);
        this.width = recipeScroll.getSizeX() + 14 + RIGHT_X;

        this.recipeDisplay = new CompoundDisplay()
                .setSize(new V3(64, 64));
        this.recipeNameText = new Text()
                .setScale(1.5)
                .setClientAutoSkip((RIGHT_X - 64 - 14) / 1.5);
        this.recipeDurationText = new Text();
        VerticalLayout recipeTextLayout = new VerticalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(recipeNameText, recipeDurationText);
        HorizontalLayout recipeHeader = new HorizontalLayout()
                .setSpacing(14)
                .addChild(recipeDisplay, recipeTextLayout);

        this.ingredientsLayout = new ResourceLayout();
        ingredientsLayout.setOriginAndAlign(Relative.CENTER);
        Container ingredientsContainer = new Container()
                .setSize(new V3(RIGHT_X, 32))
                .addChild(ingredientsLayout);
        AbstractElement<?> ingredientsBlock = AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_INGREDIENTS, RIGHT_X, ingredientsContainer);

        this.recipeSpeedupLayout = new ResourceLayout();
        recipeSpeedupLayout.setOriginAndAlign(Relative.CENTER);
        Container recipeSpeedupContainer = new Container()
                .setSize(new V3(RIGHT_X, 32))
                .addChild(recipeSpeedupLayout);
        this.speedupBlock = AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_SPEEDUP, RIGHT_X, recipeSpeedupContainer);

        this.amountInput = new AmountInput();
        amountInput.setSize(new V3(RIGHT_X, BUTTON_Y));
        amountInput.setChangeListener(amount -> updateRecipeCost());

        this.totalDurationText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        Container totalDurationContainer = new Container()
                .setSize(new V3(RIGHT_X, 16))
                .addChild(totalDurationText);

        this.craftButton = new Button(BeeSwarmI18n.BLENDER_MENU_START)
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(new V3(RIGHT_X, BUTTON_Y));
        craftButton.registerEvent(ButtonLeftActionEvent.class, event -> startCraft());

        VerticalLayout recipeLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(recipeHeader, ingredientsBlock, speedupBlock, amountInput, totalDurationContainer, craftButton);

        HorizontalLayout topLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(recipesBlock, recipeLayout);

        this.craftDisplay = new CompoundDisplay()
                .setSize(new V3(CRAFT_ICON, CRAFT_ICON));
        this.craftNameText = new Text()
                .setClientAutoSkip(width - CRAFT_ICON - 14);
        this.craftProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(width - CRAFT_ICON - 14, 24));
        VerticalLayout craftTextLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(craftNameText, craftProgressBar);
        HorizontalLayout craftHeader = new HorizontalLayout()
                .setSpacing(14)
                .addChild(craftDisplay, craftTextLayout);

        this.craftSpeedupText = new Text(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_PRICE)
                .setOriginAndAlign(Relative.LEFT);
        this.craftSpeedupLayout = new ResourceLayout();
        craftSpeedupLayout.setOriginAndAlign(Relative.RIGHT);
        Container craftSpeedupContainer = new Container()
                .setSize(new V3(width, 32))
                .addChild(craftSpeedupText, craftSpeedupLayout);

        V3 buttonSize = new V3((width - 10) / 2, BUTTON_Y);
        this.speedupButton = new Button(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_BUTTON)
                .setButtonColor(AbstractMenu.FEATURE_BUTTON)
                .setSize(buttonSize);
        speedupButton.registerEvent(ButtonLeftActionEvent.class, event -> speedup());
        this.claimButton = new Button(BeeSwarmI18n.BLENDER_MENU_CLAIM_BUTTON)
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(buttonSize);
        claimButton.registerEvent(ButtonLeftActionEvent.class, event -> claim());
        HorizontalLayout craftButtons = new HorizontalLayout()
                .setSpacing(10)
                .addChild(speedupButton, claimButton);

        this.craftLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(craftHeader, craftSpeedupContainer, craftButtons);
        this.idleText = new Text(BeeSwarmI18n.BLENDER_MENU_IDLE)
                .setOriginAndAlign(Relative.CENTER);
        // Advances the craft progress every frame; the text only changes when what it shows does
        Container craftContainer = new Container() {
            @Override
            public void render(double partialTicks, double mouseX, double mouseY) {
                updateCraftProgress();
                super.render(partialTicks, mouseX, mouseY);
            }
        };
        craftContainer.setSize(new V3(width, CRAFT_ICON + 32 + BUTTON_Y + 10 * 2))
                .addChild(craftLayout, idleText);
        AbstractElement<?> craftBlock = AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_CURRENT_CRAFT, width, craftContainer);

        VerticalLayout layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(topLayout, craftBlock);
        getRootElement().addChild(layout);
        setHeader(BeeSwarmI18n.BLENDER_MENU_TITLE);
    }

    public void setData(OpenBlenderMenuPayload payload) {
        this.waitingForServer = false;
        this.balance = payload.getBalance();

        List<Recipe> recipes = new ArrayList<>();
        for (BlenderRecipeData data : payload.getRecipes()) {
            recipes.add(new Recipe(data));
        }

        this.craft = payload.getCraft();
        this.craftReceivedAt = System.currentTimeMillis();
        this.craftProgressKey = null;
        updateCraft();

        String selectedName = selected == null ? null : selected.data.getItemName();
        this.selected = null;
        this.selectedElement = null;
        List<AbstractElement<?>> elements = new ArrayList<>();
        // The recipe selected before the refresh stays selected, the first one otherwise
        Recipe toSelect = null;
        Button toSelectElement = null;
        boolean reselected = false;
        for (Recipe recipe : recipes) {
            Button element = createRecipeElement(recipe);
            elements.add(element);
            boolean wasSelected = recipe.data.getItemName().equals(selectedName);
            if (!reselected && (toSelect == null || wasSelected)) {
                toSelect = recipe;
                toSelectElement = element;
                reselected = wasSelected;
            }
        }
        recipeScroll.renderLoadedChildren(elements);
        recipeScroll.updateLazyState(false, elements.isEmpty());

        if (toSelect != null) {
            selectRecipe(toSelect, toSelectElement);
        } else {
            updateRecipeCost();
        }
    }

    private Button createRecipeElement(Recipe recipe) {
        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(52, 52))
                .setOriginAndAlign(Relative.CENTER)
                .apply(recipe.data.getItem());
        Button element = new Button()
                .setButtonColor(AbstractMenu.ITEM_BUTTON)
                .setSize(ITEM_SIZE)
                .addChild(display);
        Tooltip.add(element, () -> Tooltip.update(recipe.data.getItem()));
        element.registerEvent(ButtonLeftActionEvent.class, event -> selectRecipe(recipe, element));
        return element;
    }

    private void selectRecipe(Recipe recipe, Button element) {
        if (selectedElement != null) {
            selectedElement.setActiveInstant(true);
        }
        this.selected = recipe;
        this.selectedElement = element;
        // An inactive item button is the selected one, see AbstractMenu.ITEM_BUTTON
        element.setActiveInstant(false);

        BlenderRecipeData data = recipe.data;
        recipeDisplay.apply(data.getItem());
        recipeNameText.setValue(data.getItem().getDisplayName());
        recipeDurationText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_CRAFT_DURATION,
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS, data.getCraftDurationMillis())));

        boolean canSpeedup = data.getSpeedupPrice() != null && !data.getSpeedupPrice().isEmpty();
        speedupBlock.getTitleElement().setTitle(canSpeedup
                ? SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_PER, data.getSpeedupQuantity().getFormatted())
                : BeeSwarmI18n.BLENDER_MENU_SPEEDUP_UNAVAILABLE);
        recipeSpeedupLayout.setResources(BlenderMenu.<GameResource>countables(
                canSpeedup ? data.getSpeedupPrice() : Collections.<GameObject>emptyList()));

        BigNumber max = recipe.getMaxCraftable(balance).atLeast(new BigNumber(1));
        amountInput.setMin(new BigNumber(1));
        amountInput.setMax(max);
        amountInput.setAmount(new BigNumber(1));
        updateRecipeCost();
    }

    /**
     * Scales the selected recipe's ingredients and total time by the amount, and updates the craft
     * button with whether the player can start it.
     */
    private void updateRecipeCost() {
        if (selected == null) {
            recipeNameText.setValue("");
            recipeDurationText.setValue("");
            totalDurationText.setValue("");
            ingredientsLayout.setResources(BlenderMenu.<GameResource>countables(Collections.emptyList()));
            setCraftButton(BeeSwarmI18n.BLENDER_MENU_SELECT_RECIPE, false);
            return;
        }

        BigNumber amount = amountInput.getAmount();
        selected.scaleIngredients(amount);
        List<GameObject> ingredients = selected.data.getIngredients();
        ingredientsLayout.setResources(BlenderMenu.<GameResource>countables(ingredients),
                BlenderMenu.<GameResource>countables(balance));

        double totalMillis = amount.toDouble() * selected.data.getCraftDurationMillis();
        totalDurationText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_TOTAL_DURATION,
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS, (long) Math.min(totalMillis, Long.MAX_VALUE))));

        if (craft != null) {
            setCraftButton(BeeSwarmI18n.BLENDER_MENU_BUSY, false);
        } else if (amount.lessThan(1) || !canAfford(ingredients, balance)) {
            setCraftButton(BeeSwarmI18n.BLENDER_MENU_INSUFFICIENT_RESOURCES, false);
        } else {
            setCraftButton(BeeSwarmI18n.BLENDER_MENU_START, !waitingForServer);
        }
    }

    private void setCraftButton(String text, boolean active) {
        craftButton.setText(text);
        craftButton.setButtonColorInstant(active ? AbstractMenu.SUCCESS_BUTTON : AbstractMenu.DANGER_BUTTON);
        craftButton.setActiveInstant(active);
    }

    private void updateCraft() {
        boolean hasCraft = craft != null;
        craftLayout.setEnabled(hasCraft);
        idleText.setEnabled(!hasCraft);
        if (!hasCraft) return;

        craftDisplay.apply(craft.getItem());
        List<GameObject> speedupPrice = craft.getSpeedupPrice() == null
                ? Collections.<GameObject>emptyList()
                : craft.getSpeedupPrice();
        craftSpeedupLayout.setResources(BlenderMenu.<GameResource>countables(speedupPrice),
                BlenderMenu.<GameResource>countables(balance));
        craftSpeedupText.setEnabled(!speedupPrice.isEmpty());
        updateCraftProgress();
    }

    private void updateCraftProgress() {
        if (craft == null) return;

        BigNumber quantity = craft.getQuantity();
        long duration = Math.max(1, craft.getCraftDurationMillis());
        long elapsed = craft.getElapsedMillis() + (System.currentTimeMillis() - craftReceivedAt);
        double totalMillis = quantity.toDouble() * duration;

        boolean complete = craft.isComplete() || elapsed >= totalMillis;
        BigNumber crafted = complete ? quantity : new BigNumber((double) elapsed / duration).atMost(quantity);
        long leftMillis = complete ? 0 : (long) Math.min(Long.MAX_VALUE, totalMillis - elapsed);
        double progress = complete ? 1 : Math.min(1, elapsed / totalMillis);
        craftProgressBar.setProgressInstant(progress);

        // Whole seconds are what the text shows, so it only changes when one passes
        String key = crafted + ":" + (leftMillis + 999) / 1000 + ":" + waitingForServer;
        if (key.equals(craftProgressKey)) return;
        this.craftProgressKey = key;

        craftNameText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_CRAFT_PROGRESS,
                craft.getItem().getDisplayName(), crafted.getFormatted(), quantity.getFormatted()));
        craftProgressBar.setText(complete
                ? BeeSwarmI18n.BLENDER_MENU_COMPLETE
                : TimeUtils.formatDuration(TimeUnit.MILLISECONDS, Math.max(1_000, leftMillis)));

        List<GameObject> speedupPrice = craft.getSpeedupPrice();
        boolean canSpeedup = !complete && speedupPrice != null && !speedupPrice.isEmpty();
        craftSpeedupLayout.setEnabled(canSpeedup);
        craftSpeedupText.setEnabled(canSpeedup);
        speedupButton.setActiveInstant(!waitingForServer && canSpeedup && canAfford(speedupPrice, balance));
        claimButton.setActiveInstant(!waitingForServer && crafted.greaterThanOrEqual(1));
    }

    private void startCraft() {
        if (selected == null || craft != null || waitingForServer) return;

        BlenderCraftPayload payload = new BlenderCraftPayload(selected.data.getItemName(), amountInput.getAmount());
        MessageService.get().sendJson(BlenderCraftPayload.CHANNEL, payload);
        waitForServer();
    }

    private void speedup() {
        if (craft == null || waitingForServer) return;

        MessageService.get().sendJson(BlenderSpeedupPayload.CHANNEL, new BlenderSpeedupPayload(craft.getItemName()));
        waitForServer();
    }

    private void claim() {
        if (craft == null || waitingForServer) return;

        MessageService.get().sendJson(BlenderClaimPayload.CHANNEL, new BlenderClaimPayload(craft.getItemName()));
        waitForServer();
    }

    /**
     * Disables every action until the server answers with a fresh {@link OpenBlenderMenuPayload}.
     */
    private void waitForServer() {
        this.waitingForServer = true;
        craftButton.setActiveInstant(false);
        speedupButton.setActiveInstant(false);
        claimButton.setActiveInstant(false);
    }

    private static boolean canAfford(List<GameObject> price, List<GameObject> balance) {
        for (GameObject required : price) {
            if (getOwned(required.getName(), balance).lessThan(((CountableItem) required).getQuantity())) {
                return false;
            }
        }
        return true;
    }

    private static BigNumber getOwned(String name, List<GameObject> balance) {
        for (GameObject owned : balance) {
            if (owned.getName().equals(name)) {
                BigNumber quantity = ((CountableItem) owned).getQuantity();
                return quantity == null ? BigNumber.ZERO : quantity;
            }
        }
        return BigNumber.ZERO;
    }

    /**
     * The payload's items are all countable; the element type only satisfies {@link ResourceLayout}'s bounds.
     */
    @SuppressWarnings("unchecked")
    private static <T extends GameObject & CountableItem> List<T> countables(List<GameObject> items) {
        return (List<T>) (List<?>) items;
    }

    /**
     * A recipe with the per-item quantities of its ingredients kept aside, since the ingredient
     * items themselves are rescaled to the selected amount for display.
     */
    private static final class Recipe {

        private final BlenderRecipeData data;
        private final List<BigNumber> baseQuantities = new ArrayList<>();

        private Recipe(BlenderRecipeData data) {
            this.data = data;
            if (data.getIngredients() == null) {
                data.setIngredients(new ArrayList<>());
            }
            for (GameObject ingredient : data.getIngredients()) {
                baseQuantities.add(((CountableItem) ingredient).getQuantity());
            }
        }

        private void scaleIngredients(BigNumber amount) {
            List<GameObject> ingredients = data.getIngredients();
            for (int i = 0; i < ingredients.size(); i++) {
                ((CountableItem) ingredients.get(i)).setQuantity(baseQuantities.get(i).multiply(amount));
            }
        }

        /**
         * @return how many items the balance pays for, {@code 0} if not even one
         */
        private BigNumber getMaxCraftable(List<GameObject> balance) {
            BigNumber max = null;
            List<GameObject> ingredients = data.getIngredients();
            for (int i = 0; i < ingredients.size(); i++) {
                BigNumber owned = getOwned(ingredients.get(i).getName(), balance);
                BigNumber craftable = owned.divide(baseQuantities.get(i)).floor();
                if (max == null || craftable.lessThan(max)) {
                    max = craftable;
                }
            }
            return max == null ? BigNumber.ZERO : max;
        }

    }

}
