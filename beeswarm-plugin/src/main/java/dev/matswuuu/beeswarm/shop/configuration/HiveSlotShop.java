package dev.matswuuu.beeswarm.shop.configuration;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotShop extends Shop<ShopProduct> {

    long[] prices;

}
