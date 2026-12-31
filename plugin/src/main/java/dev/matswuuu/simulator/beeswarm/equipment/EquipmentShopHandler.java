package dev.matswuuu.simulator.beeswarm.equipment;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.donate.PurchaseStatus;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.shop.handler.ShopHandler;

public class EquipmentShopHandler implements ShopHandler<BeeSwarmPlayer> {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;
    private final EquipmentService equipmentService;

    public EquipmentShopHandler(BeeSwarmPlayerService playerService,
                                GameObjectService gameObjectService,
                                EquipmentService equipmentService) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
        this.equipmentService = equipmentService;
    }

    @Override
    public boolean supports(BeeSwarmPlayer simulatorPlayer,
                            ShopProduct product) {
        return product.getGameObject() instanceof Equipment;
    }

    @Override
    public PurchaseStatus canPurchase(BeeSwarmPlayer simulatorPlayer,
                                      ShopProduct product,
                                      BigNumber amount) {
        Equipment equipment = product.getGameObject();
        SimulatorPlayerInventory inventory = simulatorPlayer.getInventory();
        if (inventory.getUnlimitedItems().contains(equipment.getName())) {
            return PurchaseStatus.allowed();
        }

        long freeSpace = inventory.getLimit(equipment) - inventory.countItem(equipment);
        if (totalQuantity(product, amount) > freeSpace) {
            return PurchaseStatus.denied(SimulatorI18n.of(SimulatorI18n.COMMON_INVENTORY_FULL));
        }

        return PurchaseStatus.allowed();
    }

    @Override
    public boolean proceedPurchase(BeeSwarmPlayer simulatorPlayer,
                                   ShopProduct product,
                                   BigNumber amount) {
        Equipment equipment = product.getGameObject();
        long quantity = totalQuantity(product, amount);
        Equipment bought = null;
        for (long i = 0; i < quantity; i++) {
            bought = gameObjectService.create(equipment.getName());
            if (!playerService.addItem(simulatorPlayer, bought)) {
                return false;
            }
        }

        equipmentService.equip(simulatorPlayer, bought, false);
        return true;
    }

    private long totalQuantity(ShopProduct product, BigNumber amount) {
        return product.getQuantity().multiply(amount).toLong();
    }

}
