package org.matswuuu.item.shopitem;

import org.matswuuu.user.User;

public interface ShopItemManager {
    void equip(ShopItem item, User user);

    void unequip(ShopItem item, User user);
}
