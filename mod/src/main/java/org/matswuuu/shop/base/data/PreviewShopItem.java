package org.matswuuu.shop.base.data;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class PreviewShopItem {

    int index;
    String localizedName;
    String price;
    ItemStack itemStack;

}