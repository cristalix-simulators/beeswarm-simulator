package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.item.RepeatableInventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.UsableInventoryItem;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseRightClickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItemElement extends CarvedRectangle {

    Text amountText;

    public InventoryItemElement(ConfirmationModal confirmationModal, InventoryItem item,
                                Text useItemLabel, Text repeatItemLabel) {
        amountText = new NumericText(NumberFormatter.formatNumber(item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(4, 0)
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(106, 34))
                .setPos(new V3(0, -2))
                .setColor(Palette.BLACK.alpha(0.28))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(amountText)
                .setInteractive(false);

        val name = item.getName();
        val image = new Image(name)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 10))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(false);

        setColor(Palette.GREY_DARK.alpha(0.62));
        setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62));
        setOriginAndAlign(Relative.TOP);
        setPos(new V3(0, 1));
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        registerEvent(HoverEvent.class, event -> {
            Animation.stop(image, "scale");
            if (event.isHover()) {
                smoothChangeColor(Palette.GREY_MIDDLE.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) ->
                        e.setScale(1 + 0.04 * progress)
                );
            } else {
                smoothChangeColor(Palette.GREY_DARK.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) ->
                        e.setScale(1 + 0.04 * (1 - progress)));
            }
        });

        if (item instanceof UsableInventoryItem) {
            registerEvent(MouseLeftClickEvent.class, event -> {
                confirmationModal.setCooldownId(name + "-confirmation-modal");
                confirmationModal.open("beeswarm.inventory.use2", () ->
                                ModTransferManager.get().send(ModTransferChannel.ACTIVATE_USABLE_ITEM, name)
                );
            });
            registerEvent(HoverEvent.class, event -> {
                Animation.stop(useItemLabel, "use-label");

                if (event.isHover()) {
                    useItemLabel.setEnabled(true);
                    Animation.play(useItemLabel, "use-label", 0.15, (e, progress) ->
                            useItemLabel.setAlpha(progress)
                    );
                } else {
                    Animation.play(useItemLabel, "use-label", 0.15, (e, progress) ->
                            useItemLabel.setAlpha(1 - progress)
                    ).onComplete(e -> useItemLabel.setEnabled(false));
                }
            });
        }
        if (item instanceof RepeatableInventoryItem) {
            val repeatableItem = (RepeatableInventoryItem) item;
            setOutlineColor(
                    (repeatableItem.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));

            registerEvent(MouseRightClickEvent.class, event -> {
                repeatableItem.setEnabled(!repeatableItem.isEnabled());
                setOutlineColor(
                        (repeatableItem.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));
                ModTransferManager.get().send(ModTransferChannel.SWITCH_REPEATABLE_ITEM_STATE, name);
            });
            registerEvent(HoverEvent.class, event -> {
                Animation.stop(repeatItemLabel, "repeat-label");

                if (event.isHover()) {
                    repeatItemLabel.setEnabled(true);
                    Animation.play(repeatItemLabel, "repeat-label", 0.15, (e, progress) ->
                            repeatItemLabel.setAlpha(progress)
                    );
                } else {
                    Animation.play(repeatItemLabel, "repeat-label", 0.15, (e, progress) ->
                            repeatItemLabel.setAlpha(1 - progress)
                    ).onComplete(e -> repeatItemLabel.setEnabled(false));
                }
            });
        }
    }

}
