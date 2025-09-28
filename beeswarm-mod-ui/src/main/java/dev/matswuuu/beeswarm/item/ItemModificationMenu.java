package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.payload.item.modifier.SetItemModifierPayload;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.TutorialId;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemModificationMenu extends GuiScreenResize<HorizontalLayout> implements TutorialMenu {

    private static final ButtonColor BUTTON_COLOR = new ButtonColor(
            C7xColor.GRAY_DARK_62,
            C7xColor.GRAY_DARK_86,
            C7xColor.GRAY_MIDDLE_62,
            C7xColor.WHITE_28
    );

    final TutorialSequence tutorialSequence = new TutorialSequence(getTutorialId());

    final List<ItemModifier> modifiers;
    final EquipableItem modifiableItem;

    int selectedSlot;
    ItemModifier selectedModifier;

    // Left
    final VerticalScrollView<GridLayout> itemScroll;
    final VerticalLayout leftLayout;
    final CarvedRectangle noModifiersCarved;

    // Middle (stats)
    Text titleText;
    Text levelText;
    Text rarityText;

    StatsMask statsMask;
    VerticalLayout statsLayout;

    Text passiveText;
    CarvedRectangle passiveCarved;
    VerticalLayout passiveLayout;

    // Right
    final List<Button> modifierSlots = new ArrayList<>();

    // Footer
    final DropDownList filterDropDown;
    final Button equipButton;
    final Button removeButton;

    public ItemModificationMenu(EquipableItem modifiableItem, List<ItemModifier> modifiers) {
        super(new HorizontalLayout());
        this.modifiers = modifiers;
        this.modifiableItem = modifiableItem;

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
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP);
        tutorialSequence.addHint(itemScrollTutorial);

        filterDropDown = new DropDownList(
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_RARITY,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_RARITY_REVERSED,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_LEVEL,
                I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SORT_LEVEL_REVERSED
        );
        filterDropDown.registerEvent(DropDownListSelectEvent.class, event -> selectSlot(selectedSlot));

        val upgradeButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE);

        equipButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_EQUIP)
                .setButtonColor(ButtonColor.GREEN);
        equipButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new SetItemModifierPayload(selectedSlot, modifiableItem.getName(), selectedModifier.getName());
            MessageService.get().sendJson(MessageChannel.SET_ITEM_MODIFIER, payload);

            val itemStack = getItemStack(Items.CLAY_BALL, selectedModifier.getImage());
            val modifierSlot = modifierSlots.get(selectedSlot);
            modifierSlot.getElementById("item-render", ItemRender.class).setItem(itemStack);

            modifiableItem.getModifiers().put(selectedSlot, selectedModifier);
            selectSlot(selectedSlot);
        });

        removeButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_REMOVE)
                .setButtonColor(ButtonColor.RED);
        removeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new SetItemModifierPayload(selectedSlot, modifiableItem.getName(), null);
            MessageService.get().sendJson(MessageChannel.SET_ITEM_MODIFIER, payload);

            val modifierSlot = modifierSlots.get(selectedSlot);
            modifierSlot.getElementById("item-render", ItemRender.class).setItem(null);

            modifiableItem.getModifiers().remove(selectedSlot);
            selectSlot(selectedSlot);
        });

        val leftFooter = new Container()
                .setSize(new V3(itemScroll.getSize().getX(), 38))
                .addChild(filterDropDown);
        val rightFooter = new HorizontalLayout()
                .setSpacing(10)
                .addChild(upgradeButton, equipButton, removeButton);
        val footer = new HorizontalLayout()
                .setSpacing(36)
                .addChild(leftFooter, rightFooter);

        val layout = new HorizontalLayout()
                .setSpacing(36)
                .addChild(itemScrollTutorial, getInfoBlock());
        leftLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .addChild(layout, footer);

        val noModifiersText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_NO_MODIFIERS)
                .setAutoSkip(400)
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);
        noModifiersCarved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(layout.getSize())
                .addChild(noModifiersText);

        // Right
        val itemStack = getItemStack(Item.of(modifiableItem.getItemId()), modifiableItem.getImage());
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(192, 192));
        val itemLayout2 = new VerticalLayout()
                .setInset(8)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(itemRender)
                .setInteractive(true);
        itemLayout2.registerEvent(PreRenderEvent.class, event -> {
            if (itemLayout2.isHover()) {
                ItemTooltip.update(modifiableItem);
            }
        });

        val modifier1 = getModifierSlot(0);
        val modifier2 = getModifierSlot(1);
        val modifierTutorial = new TutorialHintElement(modifier2)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_HINT_SLOT)
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP);
        tutorialSequence.addHint(0, modifierTutorial);
        val group1 = new HorizontalLayout()
                .setSpacing(20)
                .addChild(modifier1, modifierTutorial);

        val modifier3 = getModifierSlot(2);
        val modifier4 = getModifierSlot(3);
        val group2 = new HorizontalLayout()
                .setSpacing(20)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(modifier3, itemLayout2, modifier4);

        val modifier5 = getModifierSlot(4);
        val modifier6 = getModifierSlot(5);
        val group3 = new HorizontalLayout()
                .setSpacing(20)
                .addChild(modifier5, modifier6);
        Collections.addAll(modifierSlots, modifier1, modifier2, modifier3, modifier4, modifier5, modifier6);

        val rightLayout = new VerticalLayout()
                .setSpacing(20)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(group1, group2, group3);

        getRootElement()
                .setSpacing(48)
                .addChild(leftLayout, noModifiersCarved, rightLayout);
        setOpenAnimation(true);
        setCloseAnimation(true);

        init();
        selectSlot(0);
    }

    private static ItemStack getItemStack(Item item, String value) {
        return ItemBuilder.builder(item)
                .tagInfo("beeswarm", value)
                .get();
    }

    private static VerticalLayout wrap(String title, AbstractElement<?> element) {
        val titleText = new Text(title);
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(titleText, element);
    }

    @Override
    public String getTutorialId() {
        return TutorialId.ITEM_MODIFICATION;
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

    private Container getInfoBlock() {
        titleText = new Text()
                .setScale(1.24);
        levelText = new Text()
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        rarityText = new Text()
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);
        val levelCarved = new CarvedRectangle()
                .setSize(new V3(422, 32))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(levelText, rarityText);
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
                .addChild(titleText)
                .addChild(levelCarved)
                .addChild(statsLayout)
                .addChild(passiveLayout);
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

    private Button getModifierSlot(int index) {
        val itemRender = new ItemRender()
                .setId("item-render")
                .setSize(new V3(116, 116))
                .setOriginAndAlign(Relative.CENTER);
        val equippedModifier = modifiableItem.getModifiers().get(index);
        if (equippedModifier != null) {
            val itemStack = getItemStack(Items.CLAY_BALL, equippedModifier.getImage());
            itemRender.setItem(itemStack);
        }

        val button = new Button()
                .setId(String.valueOf(index))
                .setButtonColor(BUTTON_COLOR)
                .setSize(new V3(132, 132))
                .addChild(itemRender);
        button.registerEvent(ButtonLeftActionEvent.class, event -> selectSlot(index));

        return button;
    }

    private String getRarityText(ModifierRarity rarity) {
        val max = ModifierRarity.values().length;
        val ordinal = rarity.ordinal() + 1;
        val goldStars = String.join("", Collections.nCopies(ordinal, "§6\uE0D3"));
        val nullStars = String.join("", Collections.nCopies(max - ordinal, "§r\uE0D3"));
        return goldStars + nullStars;
    }

    private Color getRarityColor(ModifierRarity rarity) {
        switch (rarity) {
            case COMMON:
                return null;
            case UNCOMMON:
                return Palette.GREEN_LIGHT;
            case RARE:
                return Palette.BLUE;
            case EPIC:
                return Palette.PURPLE_LIGHT;
            case LEGENDARY:
                return Palette.YELLOW_LIGHT;
            default:
                throw new IllegalStateException(String.format("Unknown rarity %s", rarity));
        }
    }

    private Button getInventoryElement(ItemModifier itemModifier) {
        val itemStack = getItemStack(Items.CLAY_BALL, itemModifier.getImage());
        val rarityColor = getRarityColor(itemModifier.getRarity());
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(80, 80))
                .setPos(new V3(8, 8));

        val levelText = new Text(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_LEVEL, itemModifier.getLevel()))
                .setOriginAndAlign(Relative.CENTER);
        val levelCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(true, false, false, false)
                .setSize(new V3(96 - 4, 32))
                .setPos(new V3(0, -2))
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(levelText);

        val button = new Button()
                .setId(itemModifier.getName())
                .setButtonColor(BUTTON_COLOR)
                .setSize(new V3(96, 128))
                .setOutlineGradientColor(rarityColor)
                .setOutlineGradientHeight(0.2)
                .addChild(itemRender, levelCarved);
        button.registerEvent(PreRenderEvent.class, event -> {
            if (button.isHover()) {
                ItemTooltip.update(itemModifier);
            }
        });

        return button;
    }

    private void sortModifiers(List<ItemModifier> modifiers) {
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

    private void selectSlot(int slotIndex) {
        this.selectedSlot = slotIndex;
        itemScroll.clearChildren();

        modifierSlots.forEach(b ->
                b.setActiveInstant(!b.getId().equals(String.valueOf(slotIndex))));

        val modifiers = new ArrayList<>(this.modifiers);
        val currentModifiers = modifiableItem.getModifiers();
        modifiers.removeAll(currentModifiers.values());
        sortModifiers(modifiers);

        for (val modifier : modifiers) {
            val element = getInventoryElement(modifier);
            element.registerEvent(ButtonLeftActionEvent.class, event -> selectModifier(modifier));
            itemScroll.addChild(element);
        }

        val equippedModifier = currentModifiers.get(slotIndex);
        if (equippedModifier != null) {
            selectModifier(equippedModifier);
        } else if (!modifiers.isEmpty()) {
            selectModifier(modifiers.get(0));
        } else {
            leftLayout.setEnabled(false);
            noModifiersCarved.setEnabled(true);
        }
    }

    private void selectModifier(ItemModifier itemModifier) {
        this.selectedModifier = itemModifier;

        leftLayout.setEnabled(true);
        noModifiersCarved.setEnabled(false);
        itemScroll.getChildren(AbstractButton.class).forEach(b ->
                b.setActiveInstant(!b.getId().equals(itemModifier.getName())));

        val current = modifiableItem.getModifiers().containsValue(itemModifier);
        equipButton.setEnabled(!current);
        removeButton.setEnabled(current);

        titleText.setValue(itemModifier.getLocalizedName());
        levelText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_LEVEL,
                itemModifier.getLevel(), itemModifier.getMaxLevel()));
        rarityText.setValue(getRarityText(itemModifier.getRarity()));

        if (itemModifier instanceof StatItemModifier) {
            val statModifier = (StatItemModifier) itemModifier;
            statsMask.setStats(statModifier.getStats(), true);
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

}
