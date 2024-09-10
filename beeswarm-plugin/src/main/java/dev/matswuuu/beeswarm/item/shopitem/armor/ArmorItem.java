package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class ArmorItem extends AbstractShopItem implements PassiveAbility {

}
