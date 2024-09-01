package dev.matswuuu.beeswarm.event.screen.shop.large;

import dev.matswuuu.beeswarm.screen.shop.large.LargeShop;
import dev.matswuuu.beeswarm.screen.shop.large.PreviewShopItemElement;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PreOpenFullItemEvent extends AbstractEvent {

    LargeShop shop;
    PreviewShopItemElement previewItem;

}
