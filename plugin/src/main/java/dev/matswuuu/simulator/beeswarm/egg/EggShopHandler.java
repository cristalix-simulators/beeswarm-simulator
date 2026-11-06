package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.donate.PurchaseStatus;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.shop.handler.ShopHandler;

public class EggShopHandler implements ShopHandler<BeeSwarmPlayer> {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;

    public EggShopHandler(BeeSwarmPlayerService playerService,
                          GameObjectService gameObjectService) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
    }

    @Override
    public boolean supports(BeeSwarmPlayer simulatorPlayer,
                            ShopProduct product) {
        return product.getGameObject() instanceof BeeEgg;
    }

    @Override
    public PurchaseStatus canPurchase(BeeSwarmPlayer simulatorPlayer,
                                      ShopProduct product,
                                      BigNumber amount) {
        BeeEgg egg = product.getGameObject();
        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        if (inventory.getUnlimitedItems().contains(egg.getName())) {
            return PurchaseStatus.allowed();
        }

        long freeSpace = inventory.getLimit(egg) - inventory.countItem(egg);
        if (totalQuantity(product, amount) > freeSpace) {
            return PurchaseStatus.denied(SimulatorI18n.of(SimulatorI18n.COMMON_INVENTORY_FULL));
        }

        return PurchaseStatus.allowed();
    }

    @Override
    public boolean proceedPurchase(BeeSwarmPlayer simulatorPlayer,
                                   ShopProduct product,
                                   BigNumber amount) {
        BeeEgg egg = product.getGameObject();
        long quantity = totalQuantity(product, amount);
        for (long i = 0; i < quantity; i++) {
            BeeEgg playerEgg = gameObjectService.create(egg.getName());
            if (!playerService.addItem(simulatorPlayer, playerEgg)) {
                return false;
            }
        }

        return true;
    }

    private long totalQuantity(ShopProduct product, BigNumber amount) {
        return product.getQuantity().multiply(amount).toLong();
    }

}
