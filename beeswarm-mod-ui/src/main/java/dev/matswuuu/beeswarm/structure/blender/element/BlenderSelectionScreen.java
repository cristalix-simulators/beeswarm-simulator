package dev.matswuuu.beeswarm.structure.blender.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderRecipe;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.element.selector.Slider;
import gg.cristalix.enginex.event.element.SliderUpdateEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.List;
import java.util.Map;

import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderSelectionScreen extends AnimatedGuiScreen<VerticalLayout> {

    Map<String, AbstractItem> playerItems;

    Text itemNameText;
    Image image;

    Text amountText = new Text();
    Button decreaseButton = new Button("-");
    Button increaseButton = new Button("+");
    Text minText = new Text("1");
    Text maxText = new Text();
    Slider slider = new Slider(1, false);
    Text craftingTimeText = new Text();

    HorizontalLayout ingredientsLayout = new HorizontalLayout();

    Button craftButton;

    @NonFinal
    BlenderRecipe selectedRecipe;
    @NonFinal
    long amount;

    public BlenderSelectionScreen(String structureName,
                                  List<BlenderRecipe> recipes,
                                  Map<String, AbstractItem> craftingItems,
                                  Map<String, AbstractItem> playerItems) {
        this.playerItems = playerItems;

        val itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(110 * 5 + 14 * 4, 118 * 6 + 14 * 5))
                .setPos(new V3(14, 14));
        itemScroll.getLayout()
                .setColumns(5)
                .setRows(-1)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val scrollCarved = new CarvedRectangle()
                .setSize(new V3(110 * 5 + 14 * 4 + 28 + 14, 118 * 6 + 14 * 5 + 28))
                .setColor(Palette.GREY_DARK_62)
                .addChild(itemScroll);

        for (val recipe : recipes) {
            val itemName = recipe.getItemName();
            val item = craftingItems.get(itemName);
            val active = getTotal(playerItems, recipe.getIngredients()) > 0;

            val element = new CraftingItemElement(item, active);
            element.registerEvent(ButtonLeftActionEvent.class, event -> select(recipe));
            itemScroll.addChild(active ? 0 : itemScroll.getChildCount(), element);
        }

        itemNameText = new Text()
                .setScale(1.48)
                .setOriginAndAlign(Relative.TOP);
        image = new Image()
                .setSize(new V3(256, 256));
        val itemImageLayout = new VerticalLayout()
                .setInset(18)
                .setColor(Palette.GREY_DARK_62)
                .setPos(new V3(0, 128))
                .setOriginAndAlign(Relative.TOP)
                .addChild(image);

        amountText.setPos(new V3(0, -24))
                .setOriginAndAlign(Relative.TOP);
        craftingTimeText.setPos(new V3(0, 24))
                .setOriginAndAlign(Relative.BOTTOM);

        decreaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount - 1));
        increaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount + 1));
        slider.addChild(amountText, craftingTimeText);
        slider.registerEvent(SliderUpdateEvent.class, event -> {
            if (selectedRecipe == null) return;

            val progress = event.getProgress();
            val total = getTotal(playerItems, selectedRecipe.getIngredients());
            updateControls((long) Math.ceil(progress * total));
        });

        val sliderLayout = new HorizontalLayout()
                .setSpacing(24)
                .setPos(new V3(0, 128))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(decreaseButton, minText, slider, maxText, increaseButton);

        val ingredientsText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_INGREDIENTS)
                .setPos(new V3(8, 8));
        val ingredientsTextCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_62)
                .setSize(new V3(110 * 5 + 14 * 4 + 28, 32))
                .addChild(ingredientsText);
        ingredientsLayout.setSpacing(14)
                .setPos(new V3(14, 32 + 14));
        val ingredientsCarved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(110 * 5 + 14 * 4 + 28, 178))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(ingredientsTextCarved, ingredientsLayout);

        val rightBlockBlock = new Container()
                .setSize(new V3(110 * 5 + 14 * 4 + 28, 118 * 6 + 14 * 5 + 28))
                .addChild(itemNameText, itemImageLayout, sliderLayout, ingredientsCarved);

        val layout = new HorizontalLayout()
                .setSpacing(144)
                .addChild(scrollCarved, rightBlockBlock);

        val closeButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CLOSE)
                .setButtonColor(ButtonColor.RED);
        closeButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        craftButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFT)
                .setOriginAndAlign(Relative.RIGHT);
        craftButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            close();
            ModTransferManager.get().send(
                    MessageChannel.BLENDER_CRAFT_ITEM, structureName, selectedRecipe.getItemName(), amount);
        });
        val bottomContainer = new Container()
                .setSize(layout.getSize().setY(38))
                .addChild(closeButton, craftButton);

        rootElement = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, bottomContainer);

        setBlur(4);
        addChild(rootElement);

        val first = recipes.stream()
                .filter(recipe -> getTotal(playerItems, recipe.getIngredients()) > 0)
                .findFirst()
                .orElse(recipes.get(0));
        select(first);
    }

    private long getTotal(Map<String, AbstractItem> items, Map<String, Long> price) {
        return price.entrySet().stream()
                .mapToLong(e -> {
                    val item = items.get(e.getKey());
                    return item == null ? 0 : item.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
    }

    private void updateControls(long amount) {
        val enabled = selectedRecipe != null;
        minText.setEnabled(enabled);
        maxText.setEnabled(enabled);
        decreaseButton.setActive(enabled);
        increaseButton.setActive(enabled);

        if (enabled) {
            val total = getTotal(playerItems, selectedRecipe.getIngredients());
            this.amount = Math.max(1, Math.min(amount, total));
            decreaseButton.setActive(this.amount - 1 > 0);
            increaseButton.setActive(this.amount + 1 <= total);
            craftButton.setActive(total > 0);
            val value = total == 0 ? 0 : (double) amount / total;
            if (slider.getValue() != value) slider.setStep(value);

            amountText.setValue(I18n.of(
                    I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_AMOUNT, this.amount));
            val craftingTime = TimeFormatter.ofMilliseconds(selectedRecipe.getCraftTime().toMillis() * this.amount)
                    .with(TimeFormatter.TimeField.YEAR)
                    .with(TimeFormatter.TimeField.MONTH)
                    .with(TimeFormatter.TimeField.DAY)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            craftingTimeText.setValue(I18n.of(
                    I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_TIME, craftingTime));

            for (val e : ingredientsLayout.getChildren()) {
                val ingredientElement = (IngredientItemElement) e;
                ingredientElement.setAmount(this.amount);
            }
        }
    }

    private void select(BlenderRecipe value) {
        selectedRecipe = value;
        val itemName = selectedRecipe.getItemName();
        val total = getTotal(playerItems, selectedRecipe.getIngredients());

        updateControls(1);

        itemNameText.setValue(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
        ImageUtil.setTexture(image, itemName);
        maxText.setValue(String.valueOf(total));

        ingredientsLayout.clearChildren();
        for (val e : selectedRecipe.getIngredients().entrySet()) {
            val ingredientName = e.getKey();
            val amount = playerItems.containsKey(ingredientName) ?
                    playerItems.get(ingredientName).getAmount() : 0;
            val required = e.getValue();
            val element = new IngredientItemElement(ingredientName, amount, required);
            ingredientsLayout.addChild(element);
        }
    }

}
