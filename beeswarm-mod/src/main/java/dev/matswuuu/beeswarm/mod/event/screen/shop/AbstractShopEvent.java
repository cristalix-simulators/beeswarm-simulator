package dev.matswuuu.beeswarm.mod.event.screen.shop;

import dev.matswuuu.beeswarm.mod.screen.shop.AbstractShop;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbstractShopEvent<T extends AbstractShop> extends AbstractEvent {

    T shop;

}
