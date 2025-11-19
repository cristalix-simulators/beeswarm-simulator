package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.item.modification.ItemModificationMenu;
import dev.matswuuu.beeswarm.payload.item.modifier.SetItemModifierPayload;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialModal;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemModificationInventoryModal extends TutorialModal {

    final ItemModificationMenu menu;

    final VerticalLayout noModifiersLayout;

    final VerticalScrollView<GridLayout> itemScroll;
    final VerticalLayout inventoryLayout;

    // Controls
    final DropDownList filterDropDown;
    final Button equipButton;
    final Button removeButton;
    final Button upgradeButton;

    // Stats
    Text titleText;
    ModifierLevelElement levelElement;

    StatsMask statsMask;
    VerticalLayout statsLayout;

    Text passiveText;
    CarvedRectangle passiveCarved;
    VerticalLayout passiveLayout;

    @Getter
    ItemModifier selectedModifier;

    public ItemModificationInventoryModal(ItemModificationMenu menu) {
        this.menu = menu;

        val tutorialSequence = getTutorialSequence();

        itemScroll = new VerticalScrollView<>(GridLayout.class);
        val itemLayout = itemScroll.getLayout()
                .setColumns(4)
                .setRows(4)
                .setSpacing(14);
        itemScroll.setSize(new V3(
                itemLayout.getColumns() * 96 + (itemLayout.getColumns() - 1) * 14,
                itemLayout.getRows() * 128 + (itemLayout.getRows() - 1) * 14
        ));
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        val itemScrollTutorial = new TutorialHintElement(itemScroll)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_HINT_ITEM_SCROLL)
                .setTextOriginAndAlign(Relative.RIGHT, Relative.LEFT);
        tutorialSequence.addHint(itemScrollTutorial);

        filterDropDown = new DropDownList(
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_RARITY,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_RARITY_REVERSED,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_LEVEL,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_LEVEL_REVERSED
        );
        filterDropDown.registerEvent(DropDownListSelectEvent.class,
                event -> menu.selectSlot(menu.getSelectedSlot()));

        upgradeButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE);
        upgradeButton.registerEvent(ButtonLeftActionEvent.class, event ->
                menu.getUpgradeModifierModal().preOpen(selectedModifier));

        equipButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_EQUIP)
                .setButtonColor(ButtonColor.GREEN);
        equipButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val modifiableItem = menu.getModifiableItem();
            val selectedSlot = menu.getSelectedSlot();
            val selectedModifier = menu.getInventoryModal().getSelectedModifier();
            val payload = new SetItemModifierPayload(selectedSlot, modifiableItem.getName(), selectedModifier.getName());
            MessageService.get().sendJson(MessageChannel.SET_ITEM_MODIFIER, payload);

            val modifierSlots = menu.getRightLayout().getModifierSlots();
            val modifierSlot = modifierSlots.get(selectedSlot);
            val image = modifierSlot.getElementById("item-image", Image.class);
            ImageUtil.setTexture(image, selectedModifier.getTexture());

            modifiableItem.getModifiers().put(selectedSlot, selectedModifier);
            menu.selectSlot(selectedSlot);
            menu.getCharacteristicsElement().update(modifiableItem);
        });

        removeButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_REMOVE)
                .setButtonColor(ButtonColor.RED);
        removeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val modifiableItem = menu.getModifiableItem();
            val selectedSlot = menu.getSelectedSlot();
            val payload = new SetItemModifierPayload(selectedSlot, modifiableItem.getName(), null);
            MessageService.get().sendJson(MessageChannel.SET_ITEM_MODIFIER, payload);

            val modifierSlots = menu.getRightLayout().getModifierSlots();
            val modifierSlot = modifierSlots.get(selectedSlot);
            val image = modifierSlot.getElementById("item-image", Image.class);
            ImageUtil.setTexture(image, null);

            modifiableItem.getModifiers().remove(selectedSlot);
            menu.selectSlot(selectedSlot);
            menu.getCharacteristicsElement().update(modifiableItem);
        });

        val infoBlock = getInfoBlock();

        // Header
        val x = itemScroll.getSize().getX() + 24 + infoBlock.getSize().getX() + 14;
        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_INVENTORY_MODAL_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(x, 16))
                .addChild(title, closeText);

        // Footer
        val leftFooter = new Container()
                .setSize(new V3(itemScroll.getSize().getX(), 38))
                .addChild(filterDropDown);
        val rightFooter = new HorizontalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(upgradeButton, equipButton, removeButton);
        val footer = new Container()
                .setSize(new V3(x, 38))
                .addChild(leftFooter, rightFooter);

        val contentLayout = new HorizontalLayout()
                .setSpacing(36)
                .addChild(itemScrollTutorial, infoBlock);

        inventoryLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header, contentLayout, footer);

        this.noModifiersLayout = getNoModifiersLayout();
        val rootElement = new VerticalLayout()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(inventoryLayout, noModifiersLayout);
        addChild(rootElement);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(menu) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(menu) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    public static VerticalLayout wrap(String title, AbstractElement<?> element) {
        val titleText = new Text(title);
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(titleText, element);
    }

    @Override
    public TutorialSequence getTutorialSequence() {
        return menu.getTutorialSequence();
    }

    private VerticalLayout getNoModifiersLayout() {
        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_INVENTORY_MODAL_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(260, 16))
                .addChild(title, closeText);

        val noModifiersText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_NO_MODIFIERS)
                .setAutoSkip(300)
                .setOriginAndAlign(Relative.CENTER);
        return new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .addChild(header, noModifiersText);
    }

    private Container getInfoBlock() {
        titleText = new Text()
                .setScale(1.24);

        levelElement = new ModifierLevelElement();

        statsMask = new StatsMask();
        statsLayout = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_STATS, statsMask);

        passiveText = new Text()
                .setAutoSkip(422 - 14 - 20)
                .setLineHeight(24)
                .setPos(new V3(10, 10));
        passiveCarved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .addChild(passiveText);
        passiveLayout = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_PASSIVES, passiveCarved);

        val infoScroll = new VerticalScrollView<>(VerticalLayout.class)
                .setSize(new V3(422, itemScroll.getSize().getY()))
                .addChild(titleText, levelElement, statsLayout, passiveLayout);
        infoScroll.getLayout()
                .setSpacing(14);
        infoScroll.getHandle()
                .setColor(Palette.GREY_62);
        infoScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        return new Container()
                .setSize(infoScroll.getSize().add(new V3(14, 0)))
                .addChild(infoScroll);
    }

    public void selectModifier(ItemModifier itemModifier) {
        this.selectedModifier = itemModifier;
        inventoryLayout.setEnabled(true);
        noModifiersLayout.setEnabled(false);

        itemScroll.getChildren(AbstractButton.class).forEach(b ->
                b.setActiveInstant(!b.getId().equals(itemModifier.getName())));

        val current = menu.getModifiableItem().getModifiers().containsValue(itemModifier);
        equipButton.setEnabled(!current);
        removeButton.setEnabled(current);
        upgradeButton.setActiveInstant(itemModifier.getLevel() != itemModifier.getMaxLevel());

        titleText.setValue(itemModifier.getLocalizedName());
        levelElement.setLevel(itemModifier.getLevel(), itemModifier.getMaxLevel())
                .setRarity(itemModifier.getRarity());

        if (itemModifier instanceof StatItemModifier) {
            val statModifier = (StatItemModifier) itemModifier;
            statsMask.setStats(statModifier.getStats());
        }
        statsLayout.setEnabled(statsMask.hasStats());

        val passives = itemModifier.getPassives();
        val hasPassives = !passives.isEmpty();
        if (hasPassives) {
            val names = passives.stream()
                    .map(v -> I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_PASSIVE,
                            String.format(I18NPattern.PASSIVE_NAME, v),
                            String.format(I18NPattern.PASSIVE_DESCRIPTION, v))
                    )
                    .collect(Collectors.toList());
            passiveText.setValue(names);
            passiveCarved.setSize(new V3(422, passiveText.getSize().getY() + 20));
        }
        passiveLayout.setEnabled(hasPassives);
    }

    private void sortModifiers(List<ItemModifier> modifiers) {
        val modifiableItem = menu.getModifiableItem();
        val selectedSlot = menu.getSelectedSlot();
        val currentModifiers = modifiableItem.getModifiers();
        val equippedModifier = currentModifiers.get(selectedSlot);

        switch (filterDropDown.getSelected().getIndex()) {
            case 0:
                modifiers.sort(Comparator.comparing(ItemModifier::getRarity).reversed());
                break;
            case 1:
                modifiers.sort(Comparator.comparing(ItemModifier::getRarity));
                break;
            case 2:
                modifiers.sort(Comparator.comparing(ItemModifier::getLevel).reversed());
                break;
            case 3:
                modifiers.sort(Comparator.comparing(ItemModifier::getLevel));
                break;
        }

        if (equippedModifier != null) {
            modifiers.remove(equippedModifier);
            modifiers.add(0, equippedModifier);
        }
    }

    public void update(List<ItemModifier> modifiers) {
        modifiers = new ArrayList<>(modifiers);
        itemScroll.clearChildren();

        val modifiableItem = menu.getModifiableItem();
        val currentModifiers = modifiableItem.getModifiers();
        modifiers.removeAll(currentModifiers.values());
        sortModifiers(modifiers);

        for (val modifier : modifiers) {
            val element = new ModifierElement(modifier);
            element.registerEvent(ButtonLeftActionEvent.class, event -> selectModifier(modifier));
            itemScroll.addChild(element);
        }

        val selectedSlot = menu.getSelectedSlot();
        val equippedModifier = currentModifiers.get(selectedSlot);
        if (equippedModifier != null) {
            selectModifier(equippedModifier);
        } else if (!modifiers.isEmpty()) {
            selectModifier(modifiers.get(0));
        } else {
            inventoryLayout.setEnabled(false);
            noModifiersLayout.setEnabled(true);
        }
    }

}
