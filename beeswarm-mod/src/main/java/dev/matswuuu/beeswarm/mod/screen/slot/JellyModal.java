package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonActionEvent;
import ru.cristalix.enginex.event.element.InputTextUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JellyModal extends GuiModal {

    int beeIndex;
    DropDownList rarityDropDown;
    Toggle giftednessToggle;
    Input input;

    @NonFinal
    String itemName;

    public JellyModal(int beeIndex) {
        this.beeIndex = beeIndex;

        rarityDropDown = new DropDownList(
                "beeswarm.bee.rarity.rare.localized-name",
                "beeswarm.bee.rarity.epic.localized-name",
                "beeswarm.bee.rarity.legendary.localized-name"
        )
                .setSize(new V3(204, 34))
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

            ModTransferManager.get().send(ModTransferChannel.HIVE_SLOT_ITEM_USE,
                    beeIndex,
                    itemName,
                    Long.parseLong(inputText),
                    rarityDropDown.getSelected().getIndex(),
                    giftednessToggle.getStatus() == Toggle.Status.ON
            );
            Enginex.getCurrentScreen().close();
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
        input.setPlaceHolder(I18n.of("beeswarm.util.amountscreen", Utils.formatNumber(total)))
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

    public void open(String itemName, long total, boolean certainlyGifted) {
        this.itemName = itemName;
        updateTotal(total);
        setCertainlyGifted(certainlyGifted);
        super.open();
    }

}
