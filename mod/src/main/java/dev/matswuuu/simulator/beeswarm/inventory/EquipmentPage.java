package dev.matswuuu.simulator.beeswarm.inventory;

import dev.matswuuu.simulator.beeswarm.BeeSwarmTexture;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.SelectableItemElement;
import dev.matswuuu.simulator.player.SelectablePage;
import gg.cristalix.enginex.math.V3;

import java.util.LinkedHashMap;

public class EquipmentPage extends SelectablePage<Equipment> {

    public EquipmentPage(InventoryMenu menu) {
        super(menu, BeeSwarmInventorySections.EQUIPMENT, "Снаряжение");
        iconElement.getDisplay()
                .setTexture(BeeSwarmTexture.INVENTORY_EQUIPMENT)
                .setSize(new V3(48, 48));
        emptyTextElement.setValue("У Вас пока нет снаряжения");

        limitText.setEnabled(false);
        setSelectionEnabled(false);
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
        return new SelectableItemElement<>(this, item);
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
            default:
                return type.name();
        }
    }

}
