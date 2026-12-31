package dev.matswuuu.simulator.beeswarm.shop;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.donate.PurchaseStatus;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.shop.handler.ShopHandler;

import java.util.Set;

/**
 * Sells countable items of the given types by adding a stack of the bought quantity to the
 * inventory. Shop handlers are matched in no particular order, so the types must not be sold by
 * another handler.
 */
public class CountableItemShopHandler implements ShopHandler<BeeSwarmPlayer> {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;
    private final Set<Class<? extends CountableItem>> itemTypes;

    public CountableItemShopHandler(BeeSwarmPlayerService playerService,
                                    GameObjectService gameObjectService,
                                    Set<Class<? extends CountableItem>> itemTypes) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
        this.itemTypes = itemTypes;
    }

    @Override
    public boolean supports(BeeSwarmPlayer simulatorPlayer,
                            ShopProduct product) {
        GameObject gameObject = product.getGameObject();
        return itemTypes.stream().anyMatch(type -> type.isInstance(gameObject));
    }

    @Override
    public PurchaseStatus canPurchase(BeeSwarmPlayer simulatorPlayer,
                                      ShopProduct product,
                                      BigNumber amount) {
        GameObject item = product.getGameObject();
        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        if (inventory.getUnlimitedItems().contains(item.getName())) {
            return PurchaseStatus.allowed();
        }

        long freeSpace = inventory.getLimit(item) - inventory.countItem(item);
        if (totalQuantity(product, amount) > freeSpace) {
            return PurchaseStatus.denied(SimulatorI18n.of(SimulatorI18n.COMMON_INVENTORY_FULL));
        }

        return PurchaseStatus.allowed();
    }

    @Override
    public boolean proceedPurchase(BeeSwarmPlayer simulatorPlayer,
                                   ShopProduct product,
                                   BigNumber amount) {
        GameObject item = gameObjectService.create(product.getGameObject().getName());
        ((CountableItem) item).setQuantity(new BigNumber(totalQuantity(product, amount)));
        return playerService.addItem(simulatorPlayer, item);
    }

    private long totalQuantity(ShopProduct product, BigNumber amount) {
        return product.getQuantity().multiply(amount).toLong();
    }

}
