package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.element.Confirmation;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseRightClickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItemElement extends CarvedRectangle {

    Text amountText;

    public InventoryItemElement(Confirmation confirmation, InventoryItem item,
                                Text useItemLabel, Text repeatItemLabel) {
        amountText = new Text(Utils.formatNumber(item.getAmount()))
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

        setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62));
        setColor(Palette.GREY_DARK.alpha(0.62));
        setOriginAndAlign(Relative.TOP);
        setPos(new V3(0, 1));
        setSize(new V3(110, 118));
        addChild(image, textRectangle);

        registerEvent(HoverEvent.class, event -> {
            Animation.stop(image, "scale");
            if (event.isHover()) {
                smoothChangeColor(Palette.GREY_MIDDLE.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> {
                    val scale = 1 + 0.04 * progress;
                    image.setScale(new V3(scale, scale));
                });
            } else {
                smoothChangeColor(Palette.GREY_DARK.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> {
                    val scale = 1 + 0.04 * (1 - progress);
                    image.setScale(new V3(scale, scale));
                });
            }
        });

        if (item.isUsable()) {
            registerEvent(MouseLeftClickEvent.class, event -> {
                confirmation.open("beeswarm.inventory.use2", () ->
                        ModTransferManager.get().send("bss:usable_activate", name)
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
        if (item.isRepeatable()) {
            setOutlineColor(
                    (item.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));

            registerEvent(MouseRightClickEvent.class, event -> {
                item.setEnabled(!item.isEnabled());
                setOutlineColor(
                        (item.isEnabled() ? Palette.GREEN : Palette.RED).alpha(0.62));
                ModTransferManager.get().send("bss:repeatable_item", name);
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
