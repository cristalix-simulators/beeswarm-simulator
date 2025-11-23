package dev.matswuuu.beeswarm.item.modification;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modification.element.ItemCharacteristicsElement;
import dev.matswuuu.beeswarm.item.modification.element.ItemModificationInventoryModal;
import dev.matswuuu.beeswarm.item.modification.element.ItemModificationSlotElement;
import dev.matswuuu.beeswarm.item.modification.element.UpgradeModifierModal;
import dev.matswuuu.beeswarm.payload.item.modifier.SetItemModifierPayload;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.TutorialId;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.Relative;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemModificationMenu extends GuiScreenResize<HorizontalLayout> implements TutorialMenu {

    TutorialSequence tutorialSequence = new TutorialSequence(getTutorialId());

    @Getter
    List<ItemModifier> modifiers;
    @Getter
    EquipableItem modifiableItem;
    @Getter
    boolean hasDonateSlot;

    // Elements
    @Getter
    ItemModificationInventoryModal inventoryModal;
    @Getter
    UpgradeModifierModal upgradeModifierModal;

    @Getter
    ItemModificationSlotElement slotsElement;
    @Getter
    ItemCharacteristicsElement characteristicsElement;

    @Getter
    @NonFinal
    int selectedSlot;

    public ItemModificationMenu(EquipableItem modifiableItem,
                                List<ItemModifier> modifiers,
                                boolean hasDonateSlot) {
        super(new HorizontalLayout());
        this.modifiers = modifiers;
        this.modifiableItem = modifiableItem;
        this.hasDonateSlot = hasDonateSlot;

        this.inventoryModal = new ItemModificationInventoryModal(this);
        this.upgradeModifierModal = new UpgradeModifierModal(this);
        this.slotsElement = new ItemModificationSlotElement(this);
        this.characteristicsElement = new ItemCharacteristicsElement();

        val removeAllButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_REMOVE_ALL)
                .setButtonColor(ButtonColor.RED);
        removeAllButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val slots = new HashSet<>(modifiableItem.getModifiers().keySet());
            for (val slot : slots) {
                removeModifier(slot);
            }
        });
        val leftLayout = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .addChild(slotsElement, removeAllButton);

        getRootElement()
                .setSpacing(48)
                .addChild(leftLayout, characteristicsElement);
        addModal(inventoryModal);
        addModal(upgradeModifierModal);
        setOpenAnimation(true);
        setCloseAnimation(true);

        init();
        characteristicsElement.update(modifiableItem);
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

    public void selectSlot(int slotIndex) {
        this.selectedSlot = slotIndex;
        inventoryModal.update(modifiers);
        if (!inventoryModal.isActive()) {
            inventoryModal.open();
        }
    }

    public void updateModifier(ItemModifier itemModifier) {
        modifiers.stream()
                .filter(modifier -> modifier.getName().equals(itemModifier.getName()))
                .findFirst()
                .map(modifiers::indexOf)
                .ifPresent(index -> modifiers.set(index, itemModifier));
        modifiableItem.getModifiers().entrySet().stream()
                .filter(e -> e.getValue().getName().equals(itemModifier.getName()))
                .findFirst()
                .map(Map.Entry::getKey)
                .ifPresent(index -> modifiableItem.getModifiers().put(index, itemModifier));

        inventoryModal.update(modifiers);
        inventoryModal.selectModifier(itemModifier);
        upgradeModifierModal.update(itemModifier);
    }

    public void removeModifier(int slot) {
        val payload = new SetItemModifierPayload(slot, modifiableItem.getName(), null);
        MessageService.get().sendJson(MessageChannel.SET_ITEM_MODIFIER, payload);

        val modifierSlots = slotsElement.getModifierSlots();
        val modifierSlot = modifierSlots.get(slot);
        val image = modifierSlot.getElementById("item-image", Image.class);
        ImageUtil.setTexture(image, null);

        modifiableItem.getModifiers().remove(slot);
        characteristicsElement.update(modifiableItem);
    }

}
