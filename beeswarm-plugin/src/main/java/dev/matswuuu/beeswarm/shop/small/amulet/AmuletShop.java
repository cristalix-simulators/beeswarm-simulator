package dev.matswuuu.beeswarm.shop.small.amulet;

import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class AmuletShop extends AbstractSmallShop<AmuletShopItemData> {

}
