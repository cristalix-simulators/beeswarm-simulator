package dev.matswuuu.beeswarm.shop.small.hiveslot;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotSingleShop extends AbstractSingleShop<SingleProduct> {

    long[] prices;

}
