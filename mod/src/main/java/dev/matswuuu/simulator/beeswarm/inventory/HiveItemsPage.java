package dev.matswuuu.simulator.beeswarm.inventory;

import dev.matswuuu.simulator.beeswarm.BeeSwarmTexture;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.SelectableItemElement;
import dev.matswuuu.simulator.player.SelectablePage;
import gg.cristalix.enginex.math.V3;

public class HiveItemsPage extends SelectablePage<GameObject> {

    public HiveItemsPage(InventoryMenu menu) {
        super(menu, BeeSwarmInventorySections.HIVE_ITEMS, "Предметы для пчел");
        iconElement.getDisplay()
                .setTexture(BeeSwarmTexture.INVENTORY_HIVE_ITEMS)
                .setSize(new V3(48, 48));
        emptyTextElement.setValue("У Вас пока нет предметов для пчел");

        limitText.setEnabled(false);
        setSelectionEnabled(false);
        setDeletionEnabled(false);
        setLockEnabled(false);
    }

    @Override
    protected SelectableItemElement<GameObject> createElement(GameObject item) {
        return new SelectableItemElement<>(this, item);
    }

}
