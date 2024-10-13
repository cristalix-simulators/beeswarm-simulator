package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.utils.Utils;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends BindGuiScreen {

    Map<String, InventoryItemElement> itemElements = new HashMap<>();
    Text useItemLabel;
    Text repeatItemLabel;
    Text emptyText;
    VerticalScrollView<GridLayout> itemScroll;
    CarvedRectangle backgroundElement;
    ConfirmationModal confirmationModal = new ConfirmationModal();

    public InventoryScreen(int key) {
        super(key);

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
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setPos(new V3(0, 1));

        emptyText = new Text("beeswarm.inventory.empty")
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        val label = new Text("beeswarm.inventory.name")
                .setPos(new V3(0, -32))
                .setOriginAndAlign(Relative.TOP_LEFT);

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(646, 384))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(useItemLabel, repeatItemLabel, itemScroll, emptyText, label);

        addChild(backgroundElement);
        addModal(confirmationModal);
    }

    public void open(List<InventoryItem> items) {
        emptyText.setEnabled(items.isEmpty());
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
        val inventoryKey = Enginex.getClientApi().settingsManager().getBindingByName("key.inventory");
        if (code == key || code == inventoryKey.getKeyCode()) close();
        else super.keyTyped(screen, c, code);
    }

    public void reopen(List<InventoryItem> items) {
        emptyText.setEnabled(items.isEmpty());
        itemScroll.clearChilds();
        for (val item : items)
            itemScroll.addChild(itemElements.get(item.getName()));
    }

    public void addItem(InventoryItem item) {
        val element = new InventoryItemElement(
                confirmationModal, item, useItemLabel, repeatItemLabel
        );

        val tooltip = item.getTooltip();
        element.registerEvent(PreRenderEvent.class, event -> {
            if (element.isHover() && !Animation.hasAnimation(backgroundElement, "open-close"))
                tooltip.render();
        });

        itemElements.put(item.getName(), element);
    }

    public void removeItem(String itemName) {
        itemScroll.removeChild(itemElements.remove(itemName));
    }

    public void updateItem(InventoryItem item) {
        itemElements.get(item.getName()).getAmountText()
                .setValue(Utils.formatNumber(item.getAmount()));
    }

}