package dev.matswuuu.beeswarm.mod.structure.blender.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.structure.blender.data.CraftingItemData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.SliderUpdateEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderSelectionScreen extends AnimatedGuiScreen<HorizontalLayout> {

    public static final String ID = "blender-screen";

    Map<String, CraftingItemData> itemMap = new HashMap<>();
    String structureName;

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

    @NonFinal
    CraftingItemData selectedItem;
    @NonFinal
    long amount;

    public BlenderSelectionScreen(String structureName, List<CraftingItemData> items) {
        this.structureName = structureName;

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

        for (val item : items) {
            val itemName = item.getItemName();
            itemMap.put(itemName, item);

            val active = item.getTotal() > 0;
            val element = new CraftingItemElement(itemName, active);
            element.registerEvent(ButtonLeftActionEvent.class, event -> select(item));
            itemScroll.addChild(active ? 0 : itemScroll.getChildCount(), element);
        }

        itemNameText = new Text()
                .setScale(1.48)
                .setOriginAndAlign(Relative.TOP);
        image = new Image()
                .setSize(new V3(256, 256));
        val itemImageLayout = new VerticalLayout()
                .setInset(14)
                .setColor(Palette.GREY_DARK_62)
                .setPos(new V3(0, 128))
                .setOriginAndAlign(Relative.TOP)
                .addChild(image);

        amountText.setPos(new V3(0, -18))
                .setOriginAndAlign(Relative.TOP);
        craftingTimeText.setPos(new V3(0, 18))
                .setOriginAndAlign(Relative.BOTTOM);

        decreaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount - 1));
        increaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount + 1));
        slider.addChild(amountText, craftingTimeText);
        slider.registerEvent(SliderUpdateEvent.class, event -> updateControls((long) event.getProgress()));

        val sliderLayout = new HorizontalLayout()
                .setOutlineColor(Palette.RED)
                .setSpacing(14)
                .setPos(new V3(0, 128))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(minText, slider, maxText);

        val ingredientsText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_INGREDIENTS)
                .setPos(new V3(8, 8));
        val ingredientsTextCarved = new CarvedRectangle()
                .setColor(Palette.GREY_62)
                .setSize(new V3(600, 32))
                .addChild(ingredientsText);
        ingredientsLayout.setPos(new V3(14, 32 + 14));
        val ingredientsCarved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(new V3(600, 178))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(ingredientsTextCarved, ingredientsLayout);

        val rightBlockBlock = new Container()
                .setSize(new V3(800, 778))
                .addChild(itemNameText, itemImageLayout, sliderLayout, ingredientsCarved);

        rootElement = new HorizontalLayout()
                .setSpacing(36)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scrollCarved, rightBlockBlock);

        setHasImageBackground(true);
        addChild(rootElement);

        select(items.get(0));
    }

    private void updateControls(long amount) {
        val enabled = selectedItem != null;
        minText.setEnabled(enabled);
        maxText.setEnabled(enabled);
        decreaseButton.setEnabled(enabled);
        increaseButton.setEnabled(enabled);
        slider.setMoveMode(enabled);

        if (enabled) {
            val total = selectedItem.getTotal();
            this.amount = Math.max(1, Math.min(amount, total));
            decreaseButton.setEnabled(this.amount - 2 > 0);
            increaseButton.setEnabled(this.amount + 2 <= total);
//        slider.setStep(amount);

            amountText.setValue(I18n.of(
                    I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_AMOUNT, amount));
            craftingTimeText.setValue(I18n.of(
                    I18N.BEESWARM_ELEMENT_SCREEN_BLENDER_CRAFTING_TIME, selectedItem.getCraftingTime() * amount));
        }
    }

    private void select(CraftingItemData value) {
        selectedItem = value;
        val itemName = selectedItem.getItemName();
        val total = selectedItem.getTotal();

        updateControls(1);

        itemNameText.setValue(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
        image.setTexture(itemName);
        maxText.setValue(String.valueOf(total));
    }

}
