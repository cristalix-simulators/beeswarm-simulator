package dev.matswuuu.simulator.beeswarm.inventory;

import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.OtherItemsPage;
import dev.matswuuu.simulator.player.SelectableItemElement;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;

/**
 * The core "other" page, where a click on a {@link BuffItem} uses one of it.
 */
public class BeeSwarmOtherItemsPage extends OtherItemsPage {

    private boolean using;

    public BeeSwarmOtherItemsPage(InventoryMenu menu) {
        super(menu);
    }

    @Override
    protected SelectableItemElement<GameObject> createElement(GameObject gameObject) {
        SelectableItemElement<GameObject> element = super.createElement(gameObject);
        if (gameObject instanceof BuffItem) {
            element.registerEvent(ButtonLeftActionEvent.class, event -> useBuffItem((BuffItem) gameObject));
        }
        return element;
    }

    private void useBuffItem(BuffItem item) {
        if (using) {
            return;
        }
        using = true;
        menu.useItem(
                item.getName(),
                new BigNumber(1),
                () -> {
                    using = false;
                    refresh();
                },
                () -> using = false
        );
    }

}
