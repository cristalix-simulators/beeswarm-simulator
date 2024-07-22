package dev.matswuuu.beeswarm.shop.base.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShopItem extends PreviewShopItem {

    String description;
    Map<String, Integer> cost;

    @Setter
    @NonFinal
    boolean purchased;

    public ShopItem(PreviewShopItem preview, String description, Map<String, Integer> cost) {
        super(preview.getIndex(), preview.getLocalizedName(), preview.getPrice(), preview.getItemStack());
        this.description = description;
        this.cost = cost;
    }

}
