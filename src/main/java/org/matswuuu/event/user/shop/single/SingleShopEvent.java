package org.matswuuu.event.user.shop.single;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.matswuuu.shop.single.AbstractSingleShop;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class SingleShopEvent extends GamePlayerEvent<User> {

    AbstractSingleShop shop;

    public SingleShopEvent(User user, AbstractSingleShop shop) {
        super(user);
        this.shop = shop;
    }

}
