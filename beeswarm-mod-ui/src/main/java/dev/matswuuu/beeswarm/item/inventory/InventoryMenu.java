package dev.matswuuu.beeswarm.item.inventory;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.BindGuiScreen;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.inventory.control.SettingsScrollView;
import dev.matswuuu.beeswarm.item.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.item.inventory.layout.ControlLayout;
import dev.matswuuu.beeswarm.item.inventory.layout.ItemCategoryLayout;
import dev.matswuuu.beeswarm.item.inventory.modal.RepeatableItemConfigurationModal;
import dev.matswuuu.beeswarm.item.inventory.profile.EquipmentModal;
import dev.matswuuu.beeswarm.item.inventory.profile.PlayerProfileElement;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.item.usable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.beeswarm.util.TutorialId;
import dev.xdark.clientapi.gui.Screen;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.ButtonRightActionEvent;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryMenu extends BindGuiScreen<HorizontalLayout> implements TutorialMenu {

    TutorialSequence tutorialSequence = new TutorialSequence(getTutorialId());

    // Elements
    ItemCategoryLayout itemCategoryLayout;
    ControlLayout controlLayout;

    @Getter
    PlayerProfileElement profileElement;
    @Getter
    StatScrollView statScroll = new StatScrollView();
    SettingsScrollView settingsScrollView = new SettingsScrollView();
    VerticalScrollView<GridLayout> itemScroll;
    Text useItemText;
    Text repeatItemText;
    Text emptyText;

    // Modals
    ConfirmationModal confirmationModal = new ConfirmationModal(this);
    RepeatableItemConfigurationModal repeatableItemModal = new RepeatableItemConfigurationModal();
    @Getter
    EquipmentModal equipmentModal = new EquipmentModal(this);

    public InventoryMenu() {
        super(Bind.INVENTORY_BIND.getKeyCode());

        profileElement = new PlayerProfileElement(equipmentModal);

        useItemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_USE)
                .setAlpha(0)
                .setPos(new V3(0, 28))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        repeatItemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_CONFIGURE_AUTO_USE)
                .setAlpha(0)
                .setPos(new V3(0, 56))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setPos(new V3(14, 14))
                .setSize(new V3(606, 382))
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
                .addChild(profileElement, inventory);
        addChild(rootElement);
        addModal(confirmationModal);
        addModal(repeatableItemModal);
        addModal(equipmentModal);
        setModalAlpha(0.62);

        itemCategoryLayout = new ItemCategoryLayout();
        val itemCategoryTutorial = new TutorialHintElement(itemCategoryLayout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_HINT_ITEM_CATEGORY)
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP)
                .setOverrideOrigin(Relative.BOTTOM_LEFT)
                .setOverrideAlign(Relative.TOP_LEFT);

        controlLayout = getControlLayout();
        val controlLayoutTutorial = new TutorialHintElement(controlLayout)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_HINT_CONTROL)
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP)
                .setOverrideOrigin(Relative.TOP_LEFT)
                .setOverrideAlign(Relative.TOP_RIGHT);
        inventory.addChild(itemCategoryTutorial, controlLayoutTutorial);

        tutorialSequence.addHint(controlLayoutTutorial);
        tutorialSequence.addHint(itemCategoryTutorial);
        tutorialSequence.addHint(profileElement.getEquipmentTutorial());
        tutorialSequence.addHint(profileElement.getEquipmentSlotTutorial());
        tutorialSequence.addHint(profileElement.getAmuletTutorial());
        init();
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        val inventoryKey = Enginex.getClientApi().settingsManager().getBindingByName("key.inventory");
        if (code == key || code == inventoryKey.getKeyCode()) close();
        else super.keyTyped(screen, c, code);
    }

    @Override
    public String getTutorialId() {
        return TutorialId.INVENTORY;
    }

    @Override
    public TutorialSequence getTutorialSequence() {
        return tutorialSequence;
    }

    @Override
    public void open() {
        super.open();
        if (tryOpenTutorial()) {
            tutorialSequence.next();
        }
    }

    @Override
    public boolean mouseClick(InteractionManager interactionManager, int mouse) {
        onMouseClick();
        return super.mouseClick(interactionManager, mouse);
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

                if (item instanceof RepeatableUsableItem) {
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

        if (item instanceof RepeatableUsableItem) {
            val repeatableItem = (RepeatableUsableItem) item;
//            element.setOutlineColor(repeatableItem.isEnabled() ? Palette.GREEN_62 : Palette.RED_62);
            element.registerEvent(ButtonRightActionEvent.class, event -> repeatableItemModal.open(element));
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem & Inventoriable> void open(List<? extends AbstractItem> items) {
        this.key = Bind.INVENTORY_BIND.getKeyCode();

        itemScroll.clearChildren();
        for (val item : items) {
            val element = new InventoryItemElement<>((T) item);
            registerItemEvents(element);
            itemScroll.addChild(element);
        }
        emptyText.setEnabled(itemScroll.getChildren().isEmpty());
        controlLayout.setSelected(controlLayout.getSelected());

        updateCategories();
        super.open();
    }

    @SuppressWarnings("unchecked")
    public void updateItem(AbstractItem item) {
        val inventoryElement = itemScroll.getElementById(
                item.getName(), InventoryItemElement.class);
        if (inventoryElement == null) return;

        if (item.getAmount() <= 0) {
            itemScroll.removeChild(inventoryElement);
        } else {
            inventoryElement.update(item);
        }
    }

}
