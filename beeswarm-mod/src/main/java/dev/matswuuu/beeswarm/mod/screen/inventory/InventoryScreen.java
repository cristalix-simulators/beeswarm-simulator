package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.UsableItem;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.mod.screen.inventory.layout.ControlLayout;
import dev.matswuuu.beeswarm.mod.screen.inventory.layout.ItemCategoryLayout;
import dev.matswuuu.beeswarm.mod.screen.inventory.profile.PlayerProfileElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.A;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.ButtonRightActionEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.input.MouseRightReleaseEvent;
import ru.cristalix.enginex.timer.TimerManager;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreen extends BindGuiScreen<HorizontalLayout> {

    ItemCategoryLayout itemCategoryLayout;
    ControlLayout controlLayout;

    VerticalScrollView<GridLayout> itemScroll;
    Text useItemText;
    Text repeatItemText;
    Text emptyText;

    ConfirmationModal confirmationModal = new ConfirmationModal();

    public InventoryScreen(int key) {
        super(key);
        useItemText = new Text("beeswarm.inventory.use")
                .setAlpha(0)
                .setPos(new V3(0, 28))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        repeatItemText = new Text("beeswarm.inventory.autouse")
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

        emptyText = new Text("beeswarm.inventory.empty")
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);

        val inventory = new CarvedRectangle()
                .setId("inventory")
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(648, 410))
                .setColor(Palette.GREY_DARK_62)
                .addChild(useItemText, repeatItemText, itemScroll, emptyText);

        mainElement = new HorizontalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(PlayerProfileElement.INSTANCE, inventory);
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

//        layout.addControlElement("preferences", selected -> {
//            emptyText.setEnabled(false);
//        });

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

    private void registerItemEvents(InventoryItemElement element) {
        val item = element.getItem();

        if (item instanceof UsableItem) {
            element.setActive(true);
            element.registerEvent(HoverEvent.class, event -> {
                val targetAlpha = event.isHover() ? 1 : 0;

                SimpleAnimation.playAlpha(useItemText, targetAlpha,
                        Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);

                if (item instanceof RepeatableItem) {
                    SimpleAnimation.playAlpha(repeatItemText, targetAlpha,
                            Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
                }
            });

            element.registerEvent(ButtonLeftActionEvent.class, event -> {
                confirmationModal.open(I18N.BEESWARM_INVENTORY_USE2, () -> {
                    val amount = 1; // todo: Maybe later player might choose item amount
                    CommandUtils.sendCommand("item use", item.getName(), amount);
                });
            });
        }

        if (item instanceof RepeatableItem) {
            val repeatableItem = (RepeatableItem) item;
            element.setOutlineColor(repeatableItem.isEnabled() ? Palette.GREEN_62 : Palette.RED_62);

            element.registerEvent(ButtonRightActionEvent.class, event -> {
                if (repeatableItem.isEnabled()) {
                    repeatableItem.setTask(null);
                    element.setOutlineColor(Palette.RED_62);
                } else {
                    val task = Enginex.getTimerManager().every(3, self -> {
                        val amount = 1; // todo: Maybe later player might choose item amount
                        CommandUtils.sendCommand("item use", item.getName(), amount);
                    });
                    repeatableItem.setTask(task);
                    element.setOutlineColor(Palette.GREEN_62);
                }
            });
        }
    }

    public void open(List<InventoryItem> items) {
        update(items);
        super.open();
    }

    public void update(List<InventoryItem> items) {
        itemScroll.clearChilds();
        for (val item : items) {
            val element = new InventoryItemElement(item);
            registerItemEvents(element);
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