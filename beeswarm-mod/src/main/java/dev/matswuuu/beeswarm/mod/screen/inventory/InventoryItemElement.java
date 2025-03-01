package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItemElement extends Button {

    InventoryItem item;

    Text amountText;

    public InventoryItemElement(InventoryItem item) {
        this.item = item;

        amountText = new NumericText(String.format("num(%s)", item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 36))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK_28)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val name = item.getName();
        val image = new Image(name)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        setActive(false);
        setButtonColor(ButtonColor.GREY_62);
        setOriginAndAlign(Relative.TOP);
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        registerEvents();

//        if (item instanceof UsableInventoryItem) {
//            registerEvent(MouseLeftClickEvent.class, event -> {
//                confirmationModal.setCooldownId(name + "-confirmation-modal");
//                confirmationModal.open("beeswarm.inventory.use2", () ->
//                                ModTransferManager.get().send(ModTransferChannel.ACTIVATE_USABLE_ITEM, name)
//                );
//            });
//            registerEvent(HoverEvent.class, event -> {
//                Animation.stop(useItemLabel, "use-label");
//
//                if (event.isHover()) {
//                    useItemLabel.setEnabled(true);
//                    Animation.play(useItemLabel, "use-label", 0.15, (e, progress) ->
//                            useItemLabel.setAlpha(progress)
//                    );
//                } else {
//                    Animation.play(useItemLabel, "use-label", 0.15, (e, progress) ->
//                            useItemLabel.setAlpha(1 - progress)
//                    ).onComplete(e -> useItemLabel.setEnabled(false));
//                }
//            });
//        }
//        if (item instanceof RepeatableInventoryItem) {
//            val repeatableItem = (RepeatableInventoryItem) item;
//            setOutlineColor(
//                    (repeatableItem.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));
//
//            registerEvent(MouseRightClickEvent.class, event -> {
//                repeatableItem.setEnabled(!repeatableItem.isEnabled());
//                setOutlineColor(
//                        (repeatableItem.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));
//                ModTransferManager.get().send(ModTransferChannel.SWITCH_REPEATABLE_ITEM_STATE, name);
//            });
//            registerEvent(HoverEvent.class, event -> {
//                Animation.stop(repeatItemLabel, "repeat-label");
//
//                if (event.isHover()) {
//                    repeatItemLabel.setEnabled(true);
//                    Animation.play(repeatItemLabel, "repeat-label", 0.15, (e, progress) ->
//                            repeatItemLabel.setAlpha(progress)
//                    );
//                } else {
//                    Animation.play(repeatItemLabel, "repeat-label", 0.15, (e, progress) ->
//                            repeatItemLabel.setAlpha(1 - progress)
//                    ).onComplete(e -> repeatItemLabel.setEnabled(false));
//                }
//            });
//        }
    }

    private void registerEvents() {
        registerEvent(HoverEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            if (isHover) smoothChangeColor(buttonColor.getHoverColor(), 0.15);
            else smoothChangeColor(buttonColor.getDefaultColor(), 0.15);
        });
        val tooltip = new ItemTooltip(item.getName(), item.getCharacteristics(), item.getDescription());
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
    }

}
