package dev.matswuuu.beeswarm.item.modification;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.item.modification.element.ItemCharacteristicsElement;
import dev.matswuuu.beeswarm.item.modification.element.ItemModificationInventoryModal;
import dev.matswuuu.beeswarm.item.modification.element.ItemModificationSlotElement;
import dev.matswuuu.beeswarm.item.modification.element.UpgradeModifierModal;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.util.TutorialId;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.manager.InteractionManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.stream.Stream;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemModificationMenu extends GuiScreenResize<HorizontalLayout> implements TutorialMenu {

    TutorialSequence tutorialSequence = new TutorialSequence(getTutorialId());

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
    ItemCharacteristicsElement characteristicsElement;
    @Getter
    ItemModificationSlotElement rightLayout;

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
        this.characteristicsElement = new ItemCharacteristicsElement();
        this.rightLayout = new ItemModificationSlotElement(this);

        getRootElement()
                .setSpacing(48)
                .addChild(rightLayout, characteristicsElement);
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
        var index = modifiers.stream()
                .filter(modifier -> modifier.getName().equals(itemModifier.getName()))
                .findFirst()
                .map(modifiers::indexOf)
                .orElse(-1);
        if (index == -1) {
            index = modifiableItem.getModifiers().entrySet().stream()
                    .filter(e -> e.getValue().getName().equals(itemModifier.getName()))
                    .findFirst()
                    .map(Map.Entry::getKey)
                    .orElseThrow(() -> new IllegalArgumentException("Modifier not found"));
            modifiableItem.getModifiers().put(index, itemModifier);
        } else {
            modifiers.set(index, itemModifier);
        }

        inventoryModal.update(modifiers);
        inventoryModal.selectModifier(itemModifier);
        upgradeModifierModal.update(itemModifier);
    }

}
