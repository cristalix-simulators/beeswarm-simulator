package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VendingShopItemData extends SmallShopItemData {


}
