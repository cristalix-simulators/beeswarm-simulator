package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.element.Confirmation;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.input.MouseRightClickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends GuiScreen {

    Map<String, InventoryItemElement> itemElements = new HashMap<>();
    @Getter
    int key = Keyboard.KEY_E;
    Text useItemLabel;
    Text repeatItemLabel;
    VerticalScrollView<GridLayout> itemScroll;
    CarvedRectangle backgroundElement;

    Confirmation confirmation = new Confirmation();

    public InventoryScreen() {
        useItemLabel = new Text("beeswarm.inventory.use")
                .setPos(new V3(0, 30))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setEnabled(false);
        repeatItemLabel = new Text("beeswarm.inventory.autouse")
                .setPos(new V3(0, 50))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setEnabled(false);

        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(618, 356))
                .setPos(new V3(12, 42))
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setPos(new V3(0, 1));

        val label = new Text("beeswarm.inventory.name")
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(646, 412))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(useItemLabel, repeatItemLabel, itemScroll, label);

        addChild(backgroundElement);
        addModal(confirmation);
    }

    public void open(List<InventoryItem> items) {
        itemScroll.clearChilds();
        for (val item : items)
            itemScroll.addChild(itemElements.get(item.getName()));

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == key) close();
        else super.keyTyped(screen, c, code);
    }

    public void addItem(InventoryItem item) {
        val element = new InventoryItemElement(
                confirmation, item, useItemLabel, repeatItemLabel);

        val tooltip = new ItemTooltip(item);
        element.registerEvent(PreRenderEvent.class, event -> {
            if (element.isHover() && !Animation.hasAnimation(backgroundElement, "open-close"))
                tooltip.render();
        });

        itemElements.put(item.getName(), element);
    }

    public void removeItem(String itemName) {
        itemScroll.removeChild(itemElements.remove(itemName));
    }

    public void updateItem(String itemName, int amount) {
        itemElements.get(itemName).getAmountText()
                .setValue(Utils.formatNumber(amount));
    }

}