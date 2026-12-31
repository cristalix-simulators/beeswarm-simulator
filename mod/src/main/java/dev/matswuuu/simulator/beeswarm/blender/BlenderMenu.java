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
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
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
 * The blender: the recipes on the left, and on the right either the selected recipe with its
 * ingredients and the amount to craft, or, while one runs, the current craft with its progress and
 * its claim, speedup and cancel buttons.
 *
 * <p>Every action is sent to the server, which answers with a fresh {@link OpenBlenderMenuPayload}.
 * The craft progress advances locally between those, from the elapsed time the server sent.
 */
public class BlenderMenu extends AbstractMenu {

    private static final V3 ITEM_SIZE = new V3(68, 68);
    private static final int COLUMNS = 4;
    private static final int ROWS = 5;
    private static final double WIDTH = 822;
    private static final double CRAFT_ICON = 48;
    private static final double BUTTON_Y = 38;

    private LazyVerticalScroll recipeScroll;

    private CompoundDisplay recipeDisplay;
    private Text recipeNameText;
    private ResourceLayout ingredientsLayout;
    private AmountInput amountInput;
    private Text craftDurationText;
    private Text totalCraftDurationText;
    private Button craftButton;

    private AbstractElement<?> rightSelectionBlock;
    private AbstractElement<?> rightActiveBlock;
    private CompoundDisplay craftDisplay;
    private Text craftNameText;
    private Text craftProgressText;
    private ProgressBar craftProgressBar;
    private BlockElement<?> craftSpeedupBlock;
    private ResourceLayout craftSpeedupLayout;
    private Button claimButton;
    private Button speedupButton;
    private Button cancelButton;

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
        AbstractElement<?> leftBlock = leftBlock();

        double rightWidth = WIDTH - leftBlock.getSizeX() - 14;
        double rightHeight = leftBlock.getSizeY();
        this.rightSelectionBlock = rightSelectionBlock(rightWidth, rightHeight);
        this.rightActiveBlock = rightActiveBlock(rightWidth, rightHeight);
        // Only one of them is enabled at a time, see updateCraft
        Container rightBlock = new Container()
                .setSize(new V3(rightWidth, rightHeight))
                .addChild(rightSelectionBlock, rightActiveBlock);
        rightActiveBlock.setEnabled(false);

        HorizontalLayout layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftBlock, rightBlock);
        getRootElement()
                .addChild(layout);
        setHeader(BeeSwarmI18n.BLENDER_MENU_TITLE);
    }

    private AbstractElement<?> leftBlock() {
        this.recipeScroll = new LazyVerticalScroll()
                .setEmptyText(BeeSwarmI18n.BLENDER_MENU_RECIPES_EMPTY)
                .setElementSize(ITEM_SIZE)
                .setGrid(COLUMNS, ROWS)
                .setSpacing(8);
        recipeScroll.setHasMoreData(() -> false);

        return new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(recipeScroll);
    }

    private AbstractElement<?> rightSelectionBlock(double width, double height) {
        double contentWidth = width - 28;

        this.recipeDisplay = new CompoundDisplay()
                .setSize(new V3(64, 64));
        this.recipeNameText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setScale(1.55)
                .setClientAutoSkip((width - 64 - 14) / 2 / 1.55);
        HorizontalLayout nameLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(recipeDisplay, recipeNameText);

        this.ingredientsLayout = new ResourceLayout();;

        this.craftDurationText = new Text();
        this.totalCraftDurationText = new Text();
        VerticalLayout craftDurationLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(craftDurationText, totalCraftDurationText);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(
                        nameLayout,
                        AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_INGREDIENTS, contentWidth, ingredientsLayout),
                        AbstractMenu.getBlock("время крафта", contentWidth, craftDurationLayout)
                );

        this.amountInput = new AmountInput();
        amountInput.setSize(new V3(contentWidth, BUTTON_Y));
        amountInput.setChangeListener(amount -> updateRecipeCost());

        this.craftButton = new Button(BeeSwarmI18n.BLENDER_MENU_START)
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(new V3(contentWidth, 38));
        craftButton.registerEvent(ButtonLeftActionEvent.class, event -> startCraft());

        VerticalLayout controlLayout = new VerticalLayout()
                .setSpacing(10)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(amountInput, craftButton);

        return new CarvedRectangle()
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .setSize(new V3(width, height))
                .addChild(infoLayout, controlLayout);
    }

    /**
     * The running craft, shown instead of {@link #rightSelectionBlock} while there is one: the item
     * with its progress, the speedup price, and the claim, speedup and cancel buttons.
     */
    private AbstractElement<?> rightActiveBlock(double width, double height) {
        double contentWidth = width - 28;

        this.craftDisplay = new CompoundDisplay()
                .setSize(new V3(64, 64));
        this.craftNameText = new Text()
                .setFont(Font.MINECRAFT_FIVE)
                .setScale(1.55)
                .setClientAutoSkip((width - 64 - 14) / 2 / 1.55);
        HorizontalLayout nameLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(craftDisplay, craftNameText);

        this.craftProgressText = new Text()
                .setClientAutoSkip(contentWidth);
        this.craftProgressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(contentWidth, 24));
        VerticalLayout progressLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(craftProgressText, craftProgressBar);

        this.craftSpeedupLayout = new ResourceLayout();
        this.craftSpeedupBlock = AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_PRICE, contentWidth,
                craftSpeedupLayout);

        VerticalLayout infoLayout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(
                        nameLayout,
                        AbstractMenu.getBlock(BeeSwarmI18n.BLENDER_MENU_CURRENT_CRAFT, contentWidth, progressLayout),
                        craftSpeedupBlock
                );

        this.claimButton = new Button(BeeSwarmI18n.BLENDER_MENU_CLAIM_BUTTON)
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(new V3(contentWidth, BUTTON_Y));
        claimButton.registerEvent(ButtonLeftActionEvent.class, event -> claim());

        V3 halfSize = new V3((contentWidth - 10) / 2, BUTTON_Y);
        this.speedupButton = new Button(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_BUTTON)
                .setButtonColor(AbstractMenu.FEATURE_BUTTON)
                .setSize(halfSize);
        speedupButton.registerEvent(ButtonLeftActionEvent.class, event -> speedup());
        this.cancelButton = new Button(BeeSwarmI18n.BLENDER_MENU_CANCEL_BUTTON)
                .setButtonColor(AbstractMenu.DANGER_BUTTON)
                .setSize(halfSize);
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> cancel());
        HorizontalLayout craftButtons = new HorizontalLayout()
                .setSpacing(10)
                .addChild(speedupButton, cancelButton);

        VerticalLayout controlLayout = new VerticalLayout()
                .setSpacing(10)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(claimButton, craftButtons);

        // Advances the craft progress every frame; the texts only change when what they show does
        CarvedRectangle block = new CarvedRectangle() {
            @Override
            public void render(double partialTicks, double mouseX, double mouseY) {
                updateCraftProgress();
                super.render(partialTicks, mouseX, mouseY);
            }
        };
        return block
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .setSize(new V3(width, height))
                .addChild(infoLayout, controlLayout);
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

        boolean canSpeedup = data.getSpeedupPrice() != null && !data.getSpeedupPrice().isEmpty();
//        speedupBlock.getTitleElement().setTitle(canSpeedup
//                ? SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_PER, data.getSpeedupQuantity().getFormatted())
//                : BeeSwarmI18n.BLENDER_MENU_SPEEDUP_UNAVAILABLE);
//        recipeSpeedupLayout.setResources(BlenderMenu.<GameResource>countables(
//                canSpeedup ? data.getSpeedupPrice() : Collections.emptyList()));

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
        BigNumber amount = amountInput.getAmount();
        selected.scaleIngredients(amount);
        List<GameObject> ingredients = selected.data.getIngredients();
        ingredientsLayout.setResources(BlenderMenu.<GameResource>countables(ingredients),
                BlenderMenu.<GameResource>countables(balance));

        long craftDurationMillis = selected.data.getCraftDurationMillis();
        double totalMillis = amount.toDouble() * craftDurationMillis;
        craftDurationText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_CRAFT_DURATION,
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS, craftDurationMillis)));
        totalCraftDurationText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_TOTAL_DURATION,
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS, (long) totalMillis)));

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
        rightSelectionBlock.setEnabled(!hasCraft);
        rightActiveBlock.setEnabled(hasCraft);
        if (!hasCraft) return;

        craftDisplay.apply(craft.getItem());
        craftNameText.setValue(craft.getItem().getDisplayName());
        List<GameObject> speedupPrice = craft.getSpeedupPrice() == null
                ? Collections.<GameObject>emptyList()
                : craft.getSpeedupPrice();
        craftSpeedupLayout.setResources(BlenderMenu.<GameResource>countables(speedupPrice),
                BlenderMenu.<GameResource>countables(balance));
        updateCraftProgress();
    }

    private void updateCraftProgress() {
        if (craft == null) return;

        BigNumber quantity = craft.getQuantity();
        long duration = Math.max(1, craft.getCraftDurationMillis());
        long elapsed = craft.getElapsedMillis() + (System.currentTimeMillis() - craftReceivedAt);
        double totalMillis = quantity.toDouble() * duration;

        boolean complete = craft.isComplete() || elapsed >= totalMillis;
        BigNumber crafted = getCrafted();
        long leftMillis = complete ? 0 : (long) Math.min(Long.MAX_VALUE, totalMillis - elapsed);
        double progress = complete ? 1 : Math.min(1, elapsed / totalMillis);
        craftProgressBar.setProgressInstant(progress);

        // Whole seconds are what the text shows, so it only changes when one passes
        String key = crafted + ":" + (leftMillis + 999) / 1000 + ":" + waitingForServer;
        if (key.equals(craftProgressKey)) return;
        this.craftProgressKey = key;

        craftProgressText.setValue(SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_CRAFT_PROGRESS,
                crafted.getFormatted(), quantity.getFormatted()));
        craftProgressBar.setText(complete
                ? BeeSwarmI18n.BLENDER_MENU_COMPLETE
                : TimeUtils.formatDuration(TimeUnit.MILLISECONDS, Math.max(1_000, leftMillis)));

        List<GameObject> speedupPrice = craft.getSpeedupPrice();
        boolean canSpeedup = !complete && speedupPrice != null && !speedupPrice.isEmpty();
        craftSpeedupLayout.setEnabled(canSpeedup);
        craftSpeedupBlock.getTitleElement().setTitle(canSpeedup
                ? BeeSwarmI18n.BLENDER_MENU_SPEEDUP_PRICE
                : BeeSwarmI18n.BLENDER_MENU_SPEEDUP_UNAVAILABLE);
        speedupButton.setActiveInstant(!waitingForServer && canSpeedup && canAfford(speedupPrice, balance));
        cancelButton.setActiveInstant(!waitingForServer && !complete);
        claimButton.setActiveInstant(!waitingForServer && crafted.greaterThanOrEqual(1));
    }

    private void startCraft() {
        if (selected == null || craft != null || waitingForServer) return;

        BlenderCraftPayload payload = new BlenderCraftPayload(selected.data.getItemName(), amountInput.getAmount());
        MessageService.get().sendJson(BlenderCraftPayload.CHANNEL, payload);
        waitForServer();
    }

    /**
     * @return how many items of {@link #craft} are finished by now, counted locally
     */
    private BigNumber getCrafted() {
        BigNumber quantity = craft.getQuantity();
        long duration = Math.max(1, craft.getCraftDurationMillis());
        long elapsed = craft.getElapsedMillis() + (System.currentTimeMillis() - craftReceivedAt);
        if (craft.isComplete() || elapsed >= quantity.toDouble() * duration) return quantity;
        return new BigNumber((double) elapsed / duration).floor().atMost(quantity);
    }

    private void speedup() {
        if (craft == null || waitingForServer) return;

        // The craft the player confirms is the one they saw, even if a refresh lands meanwhile
        String itemName = craft.getItemName();
        String message = SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_SPEEDUP_CONFIRM,
                craft.getItem().getDisplayName(), formatPrice(craft.getSpeedupPrice()));
        confirm(message, confirmed -> {
            if (!confirmed || waitingForServer) return;

            MessageService.get().sendJson(BlenderSpeedupPayload.CHANNEL, new BlenderSpeedupPayload(itemName));
            waitForServer();
        });
    }

    private void claim() {
        if (craft == null || waitingForServer) return;

        MessageService.get().sendJson(BlenderClaimPayload.CHANNEL, new BlenderClaimPayload(craft.getItemName()));
        waitForServer();
    }

    private void cancel() {
        if (craft == null || waitingForServer) return;

        String itemName = craft.getItemName();
        BigNumber unfinished = craft.getQuantity().subtract(getCrafted());
        String message = SimulatorI18n.of(BeeSwarmI18n.BLENDER_MENU_CANCEL_CONFIRM,
                craft.getItem().getDisplayName(), unfinished.getFormatted());
        confirm(message, confirmed -> {
            if (!confirmed || waitingForServer) return;

            MessageService.get().sendJson(BlenderCancelPayload.CHANNEL, new BlenderCancelPayload(itemName));
            waitForServer();
        });
    }

    /**
     * @return the countable items as {@code "name x quantity"}, comma separated
     */
    private static String formatPrice(List<GameObject> price) {
        StringBuilder builder = new StringBuilder();
        for (GameObject item : price) {
            if (builder.length() > 0) builder.append("§r, ");
            builder.append(item.getDisplayName()).append(" §fx")
                    .append(((CountableItem) item).getQuantity().getFormatted());
        }
        return builder.toString();
    }

    /**
     * Disables every action until the server answers with a fresh {@link OpenBlenderMenuPayload}.
     */
    private void waitForServer() {
        this.waitingForServer = true;
        craftButton.setActiveInstant(false);
        speedupButton.setActiveInstant(false);
        cancelButton.setActiveInstant(false);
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
