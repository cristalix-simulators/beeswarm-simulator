package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.mod.screen.inventory.layout.ControlLayout;
import dev.matswuuu.beeswarm.mod.screen.inventory.layout.ItemCategoryLayout;
import dev.matswuuu.beeswarm.mod.screen.inventory.profile.PlayerProfileElement;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.gl.GLUtils;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends BindGuiScreen<HorizontalLayout> {

    ItemCategoryLayout itemCategoryLayout;
    ControlLayout controlLayout;

    Text emptyText;
    VerticalScrollView<GridLayout> itemScroll;
    ConfirmationModal confirmationModal = new ConfirmationModal();

    public InventoryScreen(int key) {
        super(key);
//        useItemLabel = new Text("beeswarm.inventory.use")
//                .setPos(new V3(0, 30))
//                .setOriginAndAlign(Relative.BOTTOM_LEFT)
//                .setEnabled(false);
//        repeatItemLabel = new Text("beeswarm.inventory.autouse")
//                .setPos(new V3(0, 50))
//                .setOriginAndAlign(Relative.BOTTOM_LEFT)
//                .setEnabled(false);

        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(606, 382))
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

        val inventory = new CarvedRectangle()
                .setId("inventory")
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(648, 410))
                .setColor(Palette.GREY_DARK_62)
                .addChild(itemScroll, emptyText);

        mainElement = new HorizontalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(new PlayerProfileElement(), inventory);
        addChild(mainElement);
        addModal(confirmationModal);

        itemCategoryLayout = new ItemCategoryLayout();
        controlLayout = getControlLayout();
        inventory.addChild(itemCategoryLayout, controlLayout);
    }

    private ControlLayout getControlLayout() {
        val layout = new ControlLayout();
        val inventoryElement = layout.addControlElement("inventory", selected -> {
            itemCategoryLayout.setShown(selected);
            itemScroll.setEnabled(selected);
            emptyText.setEnabled(itemScroll.getChilds().isEmpty());
        });
        layout.setSelected(inventoryElement);

        layout.addControlElement("preferences", selected -> {
            emptyText.setEnabled(false);
        });

        val statScroll = new StatScrollView();
        getElementById("inventory").addChild(statScroll);
        layout.addControlElement("stats", selected -> {
            emptyText.setEnabled(false);
            statScroll.setEnabled(selected);
            if (selected) statScroll.pendUpdate();
        });

        return layout;
    }

    private void updateCategories() {
        val categories = itemScroll.getChilds().stream()
                .map(v -> ((InventoryItemElement) v).getItem().getCategory())
                .collect(Collectors.toSet());
        itemCategoryLayout.updateCategories(categories, selectedCategory -> {
            for (val e : itemScroll.getChilds()) {
                val element = (InventoryItemElement) e;
                val enabled = selectedCategory == InventoryItem.Category.ALL ||
                        element.getItem().getCategory() == selectedCategory;
                element.setEnabled(enabled);
            }
        });
    }

    public void open(List<InventoryItem> items) {
        update(items);
        super.open();
    }

    public void update(List<InventoryItem> items) {
        itemScroll.clearChilds();
        for (val item : items) {
            val element = new InventoryItemElement(item);
            itemScroll.addChild(element);
        }
        emptyText.setEnabled(itemScroll.getChilds().isEmpty());
        controlLayout.setSelected(controlLayout.getSelected());

        updateCategories();
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        val inventoryKey = Enginex.getClientApi().settingsManager().getBindingByName("key.inventory");
        if (code == key || code == inventoryKey.getKeyCode()) close();
        else super.keyTyped(screen, c, code);
    }

}