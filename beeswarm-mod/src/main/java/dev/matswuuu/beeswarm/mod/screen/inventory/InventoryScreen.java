package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.element.text.CloseText;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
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
public class InventoryScreen extends BindGuiScreen<HorizontalLayout> {

    Map<String, InventoryItemElement> itemElements = new HashMap<>();
    Text useItemLabel;
    Text repeatItemLabel;
    Text emptyText;
    VerticalScrollView<GridLayout> itemScroll;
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
                .setSize(new V3(606, 386))
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        emptyText = new Text("beeswarm.inventory.empty")
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        val label = new CloseText(I18N.BEESWARM_INVENTORY_NAME, this::close)
                .setPos(new V3(0, -28))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val inventory = new CarvedRectangle()
                .setSize(new V3(648, 416)) // 414 + 2
                .setColor(Palette.GREY_DARK_62)
                .addChild(itemScroll, emptyText, label);

        mainElement = new HorizontalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(new PlayerProfileElement(), inventory);

        addChild(mainElement);
        addModal(confirmationModal);
    }

    public void open(List<InventoryItem> items) {
        emptyText.setEnabled(items.isEmpty());
        itemScroll.clearChilds();
        for (val item : items)
            itemScroll.addChild(itemElements.get(item.getName()));

        super.open();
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

        val tooltip = new ItemTooltip(item.getName(), item.getCharacteristics(), item.getDescription());
        element.registerEvent(PreRenderEvent.class, event -> {
            if (element.isHover() && !Animation.hasAnimation(mainElement, "open-close"))
                tooltip.render();
        });

        itemElements.put(item.getName(), element);
    }

    public void removeItem(String itemName) {
        itemScroll.removeChild(itemElements.remove(itemName));
    }

    public void updateItem(InventoryItem item) {
        itemElements.get(item.getName()).getAmountText()
                .setValue(NumberFormatter.formatNumber(item.getAmount()));
    }

}