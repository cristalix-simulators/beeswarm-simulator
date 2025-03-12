package dev.matswuuu.beeswarm.shop.small.vending.ticket;

import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import dev.matswuuu.beeswarm.shop.small.vending.VendingShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TicketVendingShop extends VendingShop<SmallShopItemData> {

    long a1 = 500_000;
    long d = 500_000;

}
