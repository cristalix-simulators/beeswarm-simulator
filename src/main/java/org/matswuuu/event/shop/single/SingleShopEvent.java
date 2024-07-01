package org.matswuuu.event.shop.single;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.event.UserEvent;
import org.matswuuu.shop.single.AbstractSingleShop;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class SingleShopEvent extends UserEvent {

    AbstractSingleShop shop;

    public SingleShopEvent(User user, AbstractSingleShop shop) {
        super(user);
        this.shop = shop;
    }

}
