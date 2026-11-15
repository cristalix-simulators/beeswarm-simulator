package dev.matswuuu.simulator.beeswarm.inventory;

import dev.matswuuu.simulator.beeswarm.BeeSwarmTexture;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.SelectableItemElement;
import dev.matswuuu.simulator.player.SelectablePage;
import gg.cristalix.enginex.math.V3;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

public class EquipmentPage extends SelectablePage<Equipment> {

    public EquipmentPage(InventoryMenu menu) {
        super(menu, BeeSwarmInventorySections.EQUIPMENT, "Снаряжение");
        iconElement.getDisplay()
                .setTexture(BeeSwarmTexture.INVENTORY_EQUIPMENT)
                .setSize(new V3(48, 48));
        emptyTextElement.setValue("У Вас пока нет снаряжения");

        limitText.setEnabled(false);
        setDeletionEnabled(false);
        setLockEnabled(false);

        LinkedHashMap<String, String> filters = new LinkedHashMap<>();
        filters.put("Все", null);
        for (EquipmentType type : EquipmentType.values()) {
            filters.put(getTypeName(type), type.name());
        }
        addFilterDropdown(filters);
        sortButton.setEnabled(false);
    }

    @Override
    protected SelectableItemElement<Equipment> createElement(Equipment item) {
        return new SelectableItemElement<Equipment>(this, item) {
            @Override
            public void setItem(Equipment item) {
                super.setItem(item);
                setSelected(item.isSelected());
            }
        };
    }

    /**
     * Selecting equips the piece in place of the one of the same type; deselecting takes it off.
     */
    @Override
    @SuppressWarnings("unchecked")
    protected void setSelected(SelectableItemElement<Equipment> element, boolean selected) {
        Equipment equipment = element.getItem();
        if (!selected) {
            equipment.setSelected(false);
            element.setSelected(false);
            sendUpdate(element);
            return;
        }

        for (SelectableItemElement<?> other : scroll.getChildren(SelectableItemElement.class)) {
            Equipment otherEquipment = ((SelectableItemElement<Equipment>) other).getItem();
            if (other != element && other.isSelected()
                    && otherEquipment.getEquipmentType() == equipment.getEquipmentType()) {
                otherEquipment.setSelected(false);
                other.setSelected(false);
            }
        }
        equipment.setSelected(true);
        element.setSelected(true);
        sendUpdate(element);
    }

    @Override
    protected List<String> getFooterText() {
        return Collections.singletonList(SimulatorI18n.of(SimulatorI18n.INVENTORY_FOOTER_EQUIP));
    }

    private static String getTypeName(EquipmentType type) {
        switch (type) {
            case HAT:
                return "Шляпы";
            case BAG:
                return "Рюкзаки";
            case BELT:
                return "Пояса";
            case BOOTS:
                return "Ботинки";
            case TOOL:
                return "Инструменты";
            case SPRINKLER:
                return "Разбрызгиватели";
            default:
                return type.name();
        }
    }

}
