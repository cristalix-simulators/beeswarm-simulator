package dev.matswuuu.beeswarm.ald.inventory;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.*;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.item.usable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import dev.matswuuu.beeswarm.BindGuiScreen;
import dev.matswuuu.beeswarm.ald.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.ald.inventory.control.SettingsScrollView;
import dev.matswuuu.beeswarm.ald.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.ald.inventory.layout.ControlLayout;
import dev.matswuuu.beeswarm.ald.inventory.layout.ItemCategoryLayout;
import dev.matswuuu.beeswarm.ald.inventory.modal.RepeatableItemConfigurationModal;
import dev.matswuuu.beeswarm.ald.inventory.profile.PlayerProfileElement;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.math.Relative;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.ButtonRightActionEvent;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;
import java.util.stream.Collectors;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryMenu extends BindGuiScreen<HorizontalLayout> {

    ItemCategoryLayout itemCategoryLayout;
    ControlLayout controlLayout;

    @Getter
    StatScrollView statScroll = new StatScrollView();
    SettingsScrollView settingsScrollView = new SettingsScrollView();
    VerticalScrollView<GridLayout> itemScroll;
    Text useItemText;
    Text repeatItemText;
    Text emptyText;

    ConfirmationModal confirmationModal = new ConfirmationModal();
    RepeatableItemConfigurationModal repeatableItemModal = new RepeatableItemConfigurationModal();

    public InventoryMenu() {
        super(Bind.INVENTORY_BIND.getKeyCode());
        useItemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_USE)
                .setAlpha(0)
                .setPos(new V3(0, 28))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        repeatItemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_CONFIGURE_AUTO_USE)
                .setAlpha(0)
                .setPos(new V3(0, 56))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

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

        emptyText = new Text(I18N.BEESWARM_INVENTORY_EMPTY)
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        val inventory = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(648, 410))
                .setColor(Palette.GREY_DARK_62)
                .addChild(useItemText, repeatItemText, itemScroll, emptyText, statScroll, settingsScrollView);

        rootElement = new HorizontalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(PlayerProfileElement.INSTANCE, inventory);
        addChild(rootElement);
        addModal(confirmationModal);
        addModal(repeatableItemModal);
        setModalAlpha(0.62);

        itemCategoryLayout = new ItemCategoryLayout();
        controlLayout = getControlLayout();
        inventory.addChild(itemCategoryLayout, controlLayout);
    }

    private ControlLayout getControlLayout() {
        val layout = new ControlLayout();
        val inventoryElement = layout.addControlElement("inventory", selected -> {
            itemCategoryLayout.setShown(selected);
            itemScroll.setEnabled(selected);
            emptyText.setEnabled(itemScroll.getChildren().isEmpty());
        });
        layout.addControlElement("settings", selected -> {
            emptyText.setEnabled(false);
            settingsScrollView.setEnabled(selected);
            if (selected) settingsScrollView.update();
        });
        layout.addControlElement("stats", selected -> {
            emptyText.setEnabled(false);
            statScroll.setEnabled(selected);
            if (selected) statScroll.pendUpdate();
        });

        layout.setSelected(inventoryElement);
        return layout;
    }

    private void updateCategories() {
        val categories = itemScroll.getChildren().stream()
                .map(v -> ((InventoryItemElement<?>) v).getItem().getCategory().name())
                .collect(Collectors.toSet());
        itemCategoryLayout.updateCategories(categories, selectedCategory -> {
            for (val e : itemScroll.getChildren()) {
                val element = (InventoryItemElement<?>) e;
                val enabled = selectedCategory.equals("ALL") ||
                        element.getItem().getCategory().name().equals(selectedCategory);
                element.setEnabled(enabled);
            }
        });
    }

    private void registerItemEvents(InventoryItemElement<?> element) {
        val item = element.getItem();

        if (item instanceof UsableItem) {
            element.setActive(true);
            element.registerEvent(HoverEvent.class, event -> {
                val targetAlpha = event.isHover() ? 1 : 0;

                SimpleAnimation.playAlpha(useItemText, targetAlpha,
                        Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);

                if (item instanceof dev.matswuuu.beeswarm.data.item.usable.RepeatableUsableItem) {
                    SimpleAnimation.playAlpha(repeatItemText, targetAlpha,
                            Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
                }
            });

            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                confirmationModal.open(I18N.BEESWARM_INVENTORY_USE2, () -> {
                    CommandUtils.sendCommand("item use", item.getName());
                });
            });
        }

        if (item instanceof dev.matswuuu.beeswarm.data.item.usable.RepeatableUsableItem) {
            val repeatableItem = (RepeatableUsableItem) item;
//            element.setOutlineColor(repeatableItem.isEnabled() ? Palette.GREEN_62 : Palette.RED_62);
            element.registerEvent(ButtonRightActionEvent.class, event -> repeatableItemModal.open(element));
        }
    }

    public <T extends AbstractItem & Inventoriable> void open(List<T> items) {
        this.key = Bind.INVENTORY_BIND.getKeyCode();

        itemScroll.clearChildren();
        for (val item : items) {
            val element = new InventoryItemElement<>(item);
            registerItemEvents(element);
            itemScroll.addChild(element);
        }
        emptyText.setEnabled(itemScroll.getChildren().isEmpty());
        controlLayout.setSelected(controlLayout.getSelected());

        updateCategories();
        super.open();
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        val inventoryKey = Enginex.getClientApi().settingsManager().getBindingByName("key.inventory");
        if (code == key || code == inventoryKey.getKeyCode()) close();
        else super.keyTyped(screen, c, code);
    }

}
