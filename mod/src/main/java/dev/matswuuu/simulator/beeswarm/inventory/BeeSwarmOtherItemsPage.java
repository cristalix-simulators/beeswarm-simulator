package dev.matswuuu.simulator.beeswarm.inventory;

import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.element.confirmation.ConfirmationElement;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.OtherItemsPage;
import dev.matswuuu.simulator.player.SelectableItemElement;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;

/**
 * The core "other" page, where a click on a {@link BuffItem}, {@link Glitter}, {@link Dice},
 * {@link SproutBean}, {@link Gumdrop} or {@link InstantConverter} uses one of it.
 */
public class BeeSwarmOtherItemsPage extends OtherItemsPage {

    public BeeSwarmOtherItemsPage(InventoryMenu menu) {
        super(menu);
    }

    @Override
    protected SelectableItemElement<GameObject> createElement(GameObject gameObject) {
        SelectableItemElement<GameObject> element = super.createElement(gameObject);
        if (gameObject instanceof BuffItem) {
            element.registerEvent(ButtonLeftActionEvent.class,
                    event -> useItem(gameObject, new BigNumber(1)));
        } else if (gameObject instanceof Glitter || gameObject instanceof Dice) {
            element.registerEvent(ButtonLeftActionEvent.class,
                    event -> useItem(gameObject, new BigNumber(1)));
        } else if (gameObject instanceof SproutBean) {
            element.registerEvent(ButtonLeftActionEvent.class,
                    event -> useItem(gameObject, new BigNumber(1)));
        } else if (gameObject instanceof Gumdrop) {
            element.registerEvent(ButtonLeftActionEvent.class,
                    event -> useItem(gameObject, new BigNumber(1)));
        } else if (gameObject instanceof InstantConverter) {
            element.registerEvent(ButtonLeftActionEvent.class, event ->
                menu.useItem(
                        gameObject.getName(),
                        new BigNumber(1),
                        this::refresh,
                        () -> {}
                )
            );
        }
        return element;
    }

    private void useItem(GameObject item, BigNumber quantity) {
        ConfirmationElement confirmationElement = confirmationModal.getElement();
        confirmationElement.setMessage(String.format("Вы уверены, что хотите использовать §a«%s?»§r", item.getDisplayName()));
        confirmationElement.setOnClick(confirmed -> {
            if (confirmed) {
                menu.useItem(
                        item.getName(),
                        quantity,
                        this::refresh,
                        () -> {}
                );
            }
        });
        confirmationElement.reset();
        confirmationModal.open();
    }

}
