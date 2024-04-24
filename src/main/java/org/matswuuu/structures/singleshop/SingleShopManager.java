package org.matswuuu.structures.singleshop;

import org.matswuuu.event.shop.PlayerSingleShopBuyEvent;
import org.matswuuu.event.structure.PlayerPressStructureEvent;

public interface SingleShopManager {

    void onPlayerSingleShopBuy(PlayerSingleShopBuyEvent event);

    void onPlayerPressStructure(PlayerPressStructureEvent event);

}
