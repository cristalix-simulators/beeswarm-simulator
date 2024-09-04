package dev.matswuuu.beeswarm.shop.small;

import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopItemData extends AbstractShopItemData {

    List<Long> amounts;
    @Builder.Default
    int basicAmount = 1;

}
