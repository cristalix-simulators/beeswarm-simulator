package org.matswuuu.structures.singleshop;

import org.matswuuu.events.shop.PlayerSingleShopBuyEvent;
import org.matswuuu.events.structure.PlayerPressStructureEvent;

public interface SingleShopManager {

    void onPlayerSingleShopBuy(PlayerSingleShopBuyEvent event);

    void onPlayerPressStructure(PlayerPressStructureEvent event);

}
