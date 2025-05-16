package dev.matswuuu.beeswarm.mod.screen.inventory.modal;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.slider.SliderUpdateEvent;
import dev.matswuuu.beeswarm.mod.element.slider.TestSlider;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.InventoryItemElement;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ToggleUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.Slider;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RepeatableItemConfigurationModal extends GuiModal {

    private static final int MIN = 1;
    private static final int MAX = 60;

    VerticalLayout rootElement;

    public RepeatableItemConfigurationModal() {
        rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.15, (element, progress) ->
                rootElement.setScale(0.5 + 0.5 * progress));
        setCloseAnimation(0.15, (element, progress) ->
                rootElement.setScale(1 - 0.5 * progress));
    }

    public void open(InventoryItemElement element) {
        val item = (RepeatableItem) element.getItem();
        val autoUseText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_AUTO_USE)
                .setOriginAndAlign(Relative.LEFT);
        val autoUseToggle = new Toggle(item.isEnabled() ? Toggle.Status.OFF : Toggle.Status.ON) // Чтобы вызвать ивент
                .setOriginAndAlign(Relative.RIGHT);
        val x = autoUseText.getSize().getX() + 16 + autoUseToggle.getSize().getX();
        val autoUseContainer = new Container()
                .setSize(new V3(x, 16))
                .addChild(autoUseText, autoUseToggle);

        val periodText = new Text();
        val periodSlider = new TestSlider(MAX, false)
                .setSize(new V3(x, 26));
        val minPeriodText = new Text(String.valueOf(MIN))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val maxPeriodText = new Text(String.valueOf(MAX))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val textContainer = new Container()
                .setSize(new V3(x, 16))
                .addChild(minPeriodText, maxPeriodText);
        val sliderLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(periodText, periodSlider, textContainer);
        periodSlider.registerEvent(SliderUpdateEvent.class, event -> {
            val usagePeriod = (int) event.getProgress();
            periodText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_REPEATABLE_ITEM_CONFIGURATION_MODAL_USE_EVERY, Math.max(1, usagePeriod)));
            item.setUsagePeriod((item.isEnabled() ? Math.max(1, usagePeriod) : usagePeriod) * 1_000);
        });
        periodSlider.setStep(item.getUsagePeriod() / 1_000D);

        autoUseToggle.registerEvent(ToggleUpdateEvent.class, event -> {
            val enabled = event.getStatus() == Toggle.Status.ON;
            periodSlider.setActive(enabled);
            item.setUsagePeriod(enabled ? 1_000 : 0);
            element.setOutlineColor(enabled ? Palette.GREEN_62 : Palette.RED_62);
        });
        autoUseToggle.setStatusInstant(item.isEnabled() ? Toggle.Status.ON : Toggle.Status.OFF);

        rootElement.clearChildren();
        rootElement.addChild(autoUseContainer, sliderLayout);

        super.open();
    }

}
