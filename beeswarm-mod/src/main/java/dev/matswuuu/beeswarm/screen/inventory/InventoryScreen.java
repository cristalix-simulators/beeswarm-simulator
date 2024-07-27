package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import dev.matswuuu.beeswarm.element.Confirmation;
import dev.matswuuu.beeswarm.event.element.ButtonConfirmEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseRightClickEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends AdvancedGuiScreen {

    GridLayout layout;
    Text useItemLabel;
    Text repeatItemLabel;

    public InventoryScreen() {
        key = Keyboard.KEY_E;
        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 5, 14);
        useItemLabel = new Text("beeswarm.inventory.use")
                .setScale(new V3(1.1, 1.1))
                .setPos(new V3(0, 30))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setEnabled(false);
        repeatItemLabel = new Text("beeswarm.inventory.autouse")
                .setScale(new V3(1.1, 1.1))
                .setPos(new V3(0, 50))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setEnabled(false);

        val label = new Text("beeswarm.inventory.name")
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val itemScroll = new VerticalScrollView<GridLayout>()
                .setSize(new V3(618, 356))
                .setPos(new V3(0, 42))
                .setOriginAndAlign(Relative.TOP)
                .addChild(layout);
        itemScroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(4, 356))
                .setPos(new V3(-2, 0));

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(646, 412))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(label, useItemLabel, repeatItemLabel, itemScroll);

        addChild(backgroundElement);
    }

    public void open(List<InventoryItem> items) {
        layout.clearChilds();
        for (val item : items)
            layout.addChild(createItemRect(item));

        super.open();
    }

    private CarvedRectangle createItemRect(InventoryItem item) {
        val text = new Text(Utils.formatNumber(item.getAmount()))
                .setOriginAndAlign(Relative.CENTER);

        val textRectangle = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(110, 36))
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.28))
                .setColor(Palette.BLACK.alpha(0.28))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(text);

        val tooltip = TooltipData.builder()
                .title(item.getLocalizedName())
                .linesArray(item.getDescription())
                .autoSkip(400)
                .build();

        val name = item.getName();
        val image = new Image(name)
                .setSize(new V3(64, 64))
                .setPos(new V3(0, 14))
                .setOriginAndAlign(Relative.TOP)
                .setTooltip(tooltip);

        val itemRectangle = new CarvedRectangle()
                .setSize(new V3(110, 118))
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(textRectangle, image);
        Consumer<HoverEvent> hoverConsumer = (event) -> {
            val hover = event.isHover();
            itemRectangle.setOutlineColor(
                    (hover ? Palette.WHITE : Palette.GREY_MIDDLE).alpha(0.62));
            textRectangle.setOutlineColor(Palette.GREY_MIDDLE.alpha(0.28));
        };
        textRectangle.registerEvent(HoverEvent.class, hoverConsumer);
        image.registerEvent(HoverEvent.class, hoverConsumer);
        itemRectangle.registerEvent(HoverEvent.class, hoverConsumer);

        if (item.isUsable()) {
            image.registerEvent(MouseLeftClickEvent.class, event -> {
                val confirmation = new Confirmation("beeswarm.inventory.use2");
                confirmation.registerEvent(ButtonConfirmEvent.class, event2 ->
                        ModTransferManager.get().send("bss:usable_activate", name));
                confirmation.open();
            });

            image.registerEvent(HoverEvent.class, event -> {
                useItemLabel.setEnabled(event.isHover());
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

            image.registerEvent(MouseRightClickEvent.class, event -> {
                item.setEnabled(!item.isEnabled());
                ModTransferManager.get().send("bss:repeatable_item", name);
                close();
            });
            image.registerEvent(HoverEvent.class, event -> {
                itemRectangle.setOutline(2);
                val state = event.isHover();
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

}