package dev.matswuuu.beeswarm.item.inventory.modal;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.element.DurationElement;
import dev.matswuuu.beeswarm.element.event.DurationUpdateEvent;
import dev.matswuuu.beeswarm.settings.ConfigurationService;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.selector.Slider;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.SliderUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsableItemModal extends GuiModal {

    Slider amountSlider;
    Text amountText;
    DurationElement durationElement;
    Button stateButton;
    VerticalLayout rootElement;

    @NonFinal
    AbstractItem item;

    @Getter
    @NonFinal
    boolean autoUsageEnabled;
    @Getter
    @NonFinal
    int amount;
    @Getter
    @NonFinal
    long period;

    public UsableItemModal(AbstractGuiScreen screen) {
        // Settings
        amountText = new Text();
        amountSlider = new Slider(9, true)
                .setSize(new V3(460 - 28, 26))
                .setOriginAndAlign(Relative.BOTTOM);
        amountSlider.registerEvent(SliderUpdateEvent.class, event -> {
            val amount = (int) event.getProgress() + 1;
            setAmount(amount);
        });

        val amountContainer = new Container()
                .setSize(new V3(460, 50))
                .addChild(amountText, amountSlider);

        val durationText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_USAGE_PERIOD)
                .setOriginAndAlign(Relative.LEFT);
        durationElement = new DurationElement()
                .setMinTime(1, TimeUnit.SECONDS)
                .add(TimeUnit.MINUTES)
                .add(TimeUnit.SECONDS);
        durationElement.setOriginAndAlign(Relative.RIGHT);
        durationElement.registerEvent(DurationUpdateEvent.class, event -> setPeriod(event.getMillis()));
        val durationContainer = new Container()
                .setSize(new V3(460, 32))
                .addChild(durationText, durationElement);

        val settingsLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(amountContainer, durationContainer);

        val buttonX = (460 - 10) / 2;
        stateButton = new Button()
                .setSize(new V3(buttonX, 38));
        stateButton.registerEvent(ButtonLeftActionEvent.class, event -> setAutoUsageEnabled(!autoUsageEnabled));

        val cancelButton = new Button()
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_CANCEL)
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(buttonX, 38));
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        val buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(stateButton, cancelButton);

        rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(settingsLayout, buttonLayout);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private static double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    private void save() {
        val itemName = item.getName();
        val configJson = ConfigurationService.get().getJson();
        val autoUsageJson = configJson.has("autoUsage") ?
                configJson.getAsJsonObject("autoUsage") : new JsonObject();
        val itemJson = autoUsageJson.has(itemName) ?
                autoUsageJson.getAsJsonObject(itemName) : new JsonObject();

        itemJson.addProperty("amount", amount);
        itemJson.addProperty("period", period);
        itemJson.addProperty("enabled", autoUsageEnabled);
        itemJson.remove("next");
        autoUsageJson.add(itemName, itemJson);
        configJson.add("autoUsage", autoUsageJson);
    }

    public UsableItemModal setAmount(int amount) {
        this.amount = amount;
        amountText.setValue(I18n.of(
                I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_AMOUNT_PER, amount
        ));
        amountSlider.setStep(amount - 1, false);
        save();
        return this;
    }

    public UsableItemModal setPeriod(long period) {
        this.period = period;
        durationElement.setTime(period, TimeUnit.MILLISECONDS);
        save();
        return this;
    }

    public UsableItemModal setAutoUsageEnabled(boolean autoUsageEnabled) {
        this.autoUsageEnabled = autoUsageEnabled;
        stateButton.setText(autoUsageEnabled ?
                I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_DISABLE :
                I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_ENABLE);
        save();
        return this;
    }

    public void open(AbstractItem item) {
        this.item = item;
        val itemName = item.getName();

        val configJson = ConfigurationService.get().getJson();
        val autoUsageJson = configJson.has("autoUsage") ?
                configJson.getAsJsonObject("autoUsage") : new JsonObject();
        val itemJson = autoUsageJson.has(itemName) ?
                autoUsageJson.getAsJsonObject(itemName) : new JsonObject();

        if (itemJson.has("amount")) {
            setAmount(itemJson.get("amount").getAsInt());
        } else {
            setAmount(1);
        }
        if (itemJson.has("period")) {
            setPeriod(itemJson.get("period").getAsLong());
        } else {
            setPeriod(1_000);
        }
        if (itemJson.has("enabled")) {
            setAutoUsageEnabled(itemJson.get("enabled").getAsBoolean());
        } else {
            setAutoUsageEnabled(false);
        }

        super.open();
    }

}
