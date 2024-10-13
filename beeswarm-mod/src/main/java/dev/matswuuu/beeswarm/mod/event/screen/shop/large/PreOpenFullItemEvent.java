package dev.matswuuu.beeswarm.mod.event.screen.shop.large;

import dev.matswuuu.beeswarm.mod.screen.shop.large.LargeShop;
import dev.matswuuu.beeswarm.mod.screen.shop.large.PreviewShopItemElement;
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
