package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.selector.Toggle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyModal extends GuiModal {

    DropDownList rarityDropDown;
    Toggle giftednessToggle;
    Input input;

    @NonFinal
    int beeIndex;
    @NonFinal
    String itemName;

    public JellyModal() {
        rarityDropDown = new DropDownList(
                BeeRarity.RARE.getLocalizedName(),
                BeeRarity.EPIC.getLocalizedName(),
                BeeRarity.LEGENDARY.getLocalizedName()
        );
        rarityDropDown.setSize(new V3(204, 34))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val rarityContainer = settingsTexts(
                I18N.BEESWARM_BEE_HIVE_RARITY,
                I18N.BEESWARM_BEE_SLOT_SCREEN_JELLY_USEUNTIL
        ).addChild(rarityDropDown);

        giftednessToggle = new Toggle()
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val giftednessContainer = settingsTexts(
                I18N.BEESWARM_BEE_HIVE_GIFTEDNESS,
                I18N.BEESWARM_BEE_SLOT_SCREEN_JELLY_USEUNTILGIFTED
        ).addChild(giftednessToggle);

        val layout = new VerticalLayout(48)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(rarityContainer, giftednessContainer);

        input = new Input()
                .setFilter("0123456789")
                .setSize(new V3(234, 34))
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(606, 272))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, input)
                .addChild(buttons());

        addChild(backgroundElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(0.5 + 0.5 * progress));
        setCloseAnimation(0.25, (element, progress) ->
                backgroundElement.setScale(1 - 0.5 * progress));
    }

    private Container settingsTexts(String name, String description) {
         val nameText = new Text(name)
                 .setOriginAndAlign(Relative.TOP_LEFT);
         val descriptionText = new Text(description)
                 .setLineHeight(24)
                 .setAutoSkip(310)
                 .setPos(new V3(0, 14))
                 .setColor(Palette.GREY_LIGHT)
                 .setOriginAndAlign(Relative.BOTTOM_LEFT);
         return new Container()
                 .setSize(new V3(582, nameText.getSize().getY() + descriptionText.getSize().getY()))
                 .addChild(nameText, descriptionText);
    }

    private HorizontalLayout buttons() {
        val confirmButton = new Button("beeswarm.util.confirm", ButtonColor.GREEN)
                .setOriginAndAlign(Relative.LEFT)
                .setSize(new V3(188, 38));
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            val inputText = input.getText();
            if (inputText.isEmpty()) return;

            ModTransferManager.get().send(MessageChannel.HIVE_SLOT_ITEM_USE,
                    beeIndex,
                    itemName,
                    Long.parseLong(inputText),
                    rarityDropDown.getSelected().getIndex(),
                    giftednessToggle.getStatus() == Toggle.Status.ON ||
                            giftednessToggle.getStatus() == Toggle.Status.MIDDLE
            );
            close();
        });

        val cancelButton = new Button("beeswarm.util.deny", ButtonColor.RED)
                .setOriginAndAlign(Relative.RIGHT)
                .setSize(new V3(188, 38));
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());

        return new HorizontalLayout(28)
                .setSize(new V3(404, 38))
                .setPos(new V3(0, 54))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(confirmButton, cancelButton);
    }

    private void updateTotal(long total) {
        input.setPlaceHolder(I18n.of("beeswarm.util.amountscreen", NumberFormatter.formatNumber(total)))
                .setText("");

        input.clearEventListeners(InputTextUpdateEvent.class);
        input.registerEvent(InputTextUpdateEvent.class, event -> {
            val text = event.getText();
            val empty = text.isEmpty();
            if (text.startsWith("0")) event.setText("1");
            if (!empty && Long.parseLong(text) > total)
                event.setText(String.valueOf(total));
        });
    }

    private void setCertainlyGifted(boolean state) {
        if (state) {
            giftednessToggle.setActive(false)
                    .setEnableMiddleStatus(true)
                    .setStatus(Toggle.Status.MIDDLE)
                    .setTooltip(I18N.BEESWARM_BEE_SLOT_SCREEN_JELLY_CERTAINLY_GIFTED);
        } else {
            giftednessToggle.setActive(true)
                    .setStatus(Toggle.Status.OFF);
        }
    }

    public void open(int beeIndex, String itemName,
                     long total, boolean certainlyGifted) {
        this.beeIndex = beeIndex;
        this.itemName = itemName;
        updateTotal(total);
        setCertainlyGifted(certainlyGifted);
        super.open();
    }

}
