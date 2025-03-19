package dev.matswuuu.beeswarm.event.user.shop;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class UserShopEvent<T extends Shop> extends GamePlayerEvent<User> {

    @GenericField
    T shop;

    public UserShopEvent(User gamePlayer, T shop) {
        super(gamePlayer);
        this.shop = shop;
    }

}
