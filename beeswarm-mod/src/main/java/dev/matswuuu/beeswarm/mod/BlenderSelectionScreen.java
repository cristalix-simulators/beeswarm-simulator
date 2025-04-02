package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.SliderUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderSelectionScreen
        extends AnimatedGuiScreen<HorizontalLayout> implements UpdatingElement<BlenderItemDefinition> {

    public static final String ID = "blender-screen";

    Map<String, BlenderItemDefinition> items = new HashMap<>();

    Text itemNameText;
    Image image;

    Text amountText = new Text();
    Button decreaseButton = new Button("-");
    Button increaseButton = new Button("+");
    Text maxText = new Text();
    Slider slider = new Slider();
    Text craftingTimeText = new Text();

    HorizontalLayout ingredientsLayout = new HorizontalLayout();

    @NonFinal
    String selectedItem;
    @NonFinal
    int total;
    @NonFinal
    int amount;

    public BlenderSelectionScreen(Collection<String> items) {
        val itemScroll = new VerticalScrollView<>(GridLayout.class);
        itemScroll.getLayout()
                .setColumns(5)
                .setRows(-1)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        for (val itemName : items) {
            itemScroll.addChild(new BlenderItemElement(itemName));
            this.items.put(itemName, null);
        }

        itemNameText = new Text()
                .setScale(1.24);
        image = new Image()
                .setSize(new V3(64, 64));

        amountText.setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.TOP);
        craftingTimeText.setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.BOTTOM);

        decreaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount - 1));
        increaseButton.registerEvent(ButtonLeftActionEvent.class, event -> updateControls(amount + 1));
        slider.addChild(amountText, craftingTimeText);
        slider.registerEvent(SliderUpdateEvent.class, event -> updateControls((int) event.getProgress()));

        val minText = new Text("1");
        val sliderLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(minText, slider, maxText);

        val itemImageLayout = new VerticalLayout()
                .setInset(14)
                .setColor(Palette.GREY_DARK_62)
                .addChild(image);

        val ingredientsText = new
        val ingredientsBlock = new CarvedRectangle()
                .setSize(new V3(800, 200)) // todo: change size
                .addChild(ingredientsLayout);

        new HorizontalLayout()
                .setSpacing(14)
                .addChild(itemScroll);
    }

    private void select(String itemName) {
        val item = items.get(itemName);
        this.selectedItem = itemName;
        if (item == null) {
            // todo: request load
        } else {
            onUpdate(item);
        }
    }

    private void updateControls(int amount) {
        this.amount = Math.max(1, Math.min(amount, total));
        decreaseButton.setEnabled(this.amount - 2 > 0);
        increaseButton.setEnabled(this.amount + 2 <= total);
        slider.setStep(amount);

        amountText.setValue(String.valueOf(amount));  // todo: add i18n text
        val item = items.get(selectedItem);
        craftingTimeText.setValue(item.getCraftingTime() * amount); // todo: add i18n text
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    @Override
    public void onUpdate(BlenderItemDefinition value, int total) {
        val itemName = value.getItemName();
        if (!selectedItem.equals(itemName)) return;

        this.total = total;
        updateControls(1);

        itemNameText.setValue(String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName));
        image.setTexture(itemName);
        maxText.setValue(String.valueOf(total));
    }

}
