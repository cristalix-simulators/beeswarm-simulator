package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class SingleShopEvent extends GamePlayerEvent<User> {

    AbstractSingleShop shop;

    public SingleShopEvent(User user, AbstractSingleShop shop) {
        super(user);
        this.shop = shop;
    }

}
