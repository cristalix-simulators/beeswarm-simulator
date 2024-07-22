package dev.matswuuu.beeswarm.inventory;


import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.elements.Confirmation;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends GuiScreen {

    public static final int key = Keyboard.KEY_E;

    Text useItemLabel = new Text("beeswarm.inventory.use")
            .setScale(new V3(1.1, 1.1))
            .setPos(new V3(0, 30))
            .setOriginAndAlign(Relative.BOTTOM_LEFT)
            .setEnabled(false);
    Text repeatItemLabel = new Text("beeswarm.inventory.autouse")
            .setScale(new V3(1.1, 1.1))
            .setPos(new V3(0, 50))
            .setOriginAndAlign(Relative.BOTTOM_LEFT)
            .setEnabled(false);
    GridLayout itemLayout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 5, 10);
    CarvedRectangle bgRectangle = new CarvedRectangle()
            .setSize(new V3(635, 420))
            .setColor(Palette.GREY_DARK.alpha(0.3))
            .setOriginAndAlign(Relative.CENTER);

    public InventoryScreen() {
        val label = new Text("beeswarm.inventory.name")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val itemScroll = new VerticalScrollView<GridLayout>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(600, 400))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP)
                .addChild(itemLayout);

        bgRectangle.addChild(label, useItemLabel, repeatItemLabel, itemScroll);
        addChild(bgRectangle);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == key)) {
            close();
        } else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

    public void open(List<InventoryItem> items) {
        itemLayout.clearChilds();
        for (val item : items)
            itemLayout.addChild(createItemRect(item));

        super.open();
        Animation.play(bgRectangle, "show", 0.2, (e1, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            bgRectangle.setAlpha(progress).getScale().set(scale);
        });
    }

    private CarvedRectangle createItemRect(InventoryItem item) {
        val text = new Text(Utils.formatNumber(item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(110, 30))
                .setColor(Palette.BLACK.alpha(0.55))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        val tooltip = TooltipData.builder()
                .title(item.getLocalizedName())
                .linesArray(item.getDescription())
                .autoSkip(400)
                .build();

        val name = item.getName();
        val image = new Image(name)
                .setSize(new V3(75, 75))
                .setPos(new V3(0, 10))
                .setOriginAndAlign(Relative.TOP)
                .setInteractive(true)
                .setTooltip(tooltip);

        val itemRectangle = new CarvedRectangle(4, 0)
                .setOutlineColor(Palette.GREY_LIGHT)
                .setSize(new V3(110, 125))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(textRectangle, image);
        image.onHover((e, state) -> itemRectangle.setOutline(state ? 2 : 0));

        if (item.isUsable()) {
            image.onLeftClick(e ->
                new Confirmation(e1 -> new AdvancedModTransfer()
                        .writeString(name)
                        .send("bss:usable_activate"),
                        "beeswarm.inventory.use2"
                ).open()
            );

            image.onHover((e, state) -> {
                useItemLabel.setEnabled(state);

                Animation.play(useItemLabel, "show", 0.2, (e1, progress) -> {
                    val scale = 0.75 + 0.25 * progress;

                    useItemLabel.setAlpha(progress).getScale().set(scale);
                });
            });
        }
        if (item.isRepeatable()) {
            itemRectangle.setOutline(2)
                    .setOutlineColor(item.isEnabled() ?
                            Palette.GREEN_LIGHT.alpha(0.62) : Palette.RED.alpha(0.62));

            image.onRightClick(e -> {
                item.setEnabled(!item.isEnabled());

                new AdvancedModTransfer()
                        .writeString(name)
                        .send("bss:repeatable_item");

                close();
            });

            image.onHover((e, state) -> {
                itemRectangle.setOutline(2);
                useItemLabel.setEnabled(state);
                repeatItemLabel.setEnabled(state);

                Animation.play(useItemLabel, "show", 0.2, (e1, progress) -> {
                    val scale = 0.75 + 0.25 * progress;

                    useItemLabel.setAlpha(progress).getScale().set(scale);
                    repeatItemLabel.setAlpha(progress).getScale().set(scale);
                });
            });
        }

        return itemRectangle;
    }

    @Override
    public void close() {
        if (Animation.hasAnimation(bgRectangle, "close")) return;
        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}