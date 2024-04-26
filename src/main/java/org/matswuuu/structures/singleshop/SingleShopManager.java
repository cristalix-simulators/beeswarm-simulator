package org.matswuuu.structures.singleshop;

import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.event.structure.UserPressStructureEvent;

public interface SingleShopManager {

    void onUserSingleShopBuy(UserSingleShopBuyEvent event);

    void onUserPressStructure(UserPressStructureEvent event);

}
